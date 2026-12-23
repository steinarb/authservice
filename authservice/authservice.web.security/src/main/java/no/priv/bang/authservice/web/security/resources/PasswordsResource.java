package no.priv.bang.authservice.web.security.resources;
/*
 * Copyright 2019-2026 Steinar Bang
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and limitations
 * under the License.
 */

import java.io.InputStream;
import jakarta.inject.Inject;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

import org.jsoup.nodes.Document;
import org.jsoup.nodes.FormElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import no.priv.bang.authservice.definitions.AuthserviceException;
import no.priv.bang.authservice.definitions.AuthservicePasswordEmptyException;
import no.priv.bang.authservice.definitions.AuthservicePasswordsNotIdenticalException;
import no.priv.bang.osgiservice.users.UserAndPasswords;
import no.priv.bang.osgiservice.users.UserManagementService;

@Path("/password")
public class PasswordsResource extends LoggedInUserResource {
    private static final String PASSWORD_HTML = "web/password.html"; // NOSONAR No variables holding secrets here, just the name of an HTML file
    private Logger logger = LoggerFactory.getLogger(PasswordsResource.class);

    @Inject
    UserManagementService useradmin;

    @GET
    @Produces(MediaType.TEXT_HTML)
    public InputStream get() {
        return getClass().getClassLoader().getResourceAsStream(PASSWORD_HTML);
    }

    @POST
    @Produces(MediaType.TEXT_HTML)
    public Response changePasswordForCurrentUser(@FormParam("password1") String password1, @FormParam("password2") String password2) {
        try {
            var user = findLoggedInUser(useradmin);
            if (!user.isPresent()) {
                logger.error("No user in the database matching the logged in user when changing password");
                return createInternalServerErrorResponse();
            }

            var passwords = UserAndPasswords.with()
                .user(user.get())
                .password1(password1)
                .password1(password2)
                .build();
            useradmin.updatePassword(passwords);

            var html = loadHtmlFileAndSetMessage(PASSWORD_HTML, "Password successfully changed");
            fillFormValues(html, password1, password2);
            return Response.ok().entity(html.html()).build();
        } catch (AuthservicePasswordsNotIdenticalException e) {
            var html = loadHtmlFileAndSetMessage(PASSWORD_HTML, "Passwords not identical: password not changed");
            fillFormValues(html, password1, password2);
            return Response.status(Status.BAD_REQUEST).entity(html.html()).build();
        } catch (AuthservicePasswordEmptyException e) {
            var html = loadHtmlFileAndSetMessage(PASSWORD_HTML, "Passwords can't be empty: password not changed");
            fillFormValues(html, password1, password2);
            return Response.status(Status.BAD_REQUEST).entity(html.html()).build();
        } catch (AuthserviceException e) {
            return createInternalServerErrorResponse();
        }
    }


    private FormElement fillFormValues(Document html, String password1, String password2) {
        var form = (FormElement) html.getElementsByTag("form").get(0);
        var emailInput = form.select("input[id=password1]");
        emailInput.val(password1);
        var firstnameInput = form.select("input[id=password2]");
        firstnameInput.val(password2);

        return form;
    }

    private Response createInternalServerErrorResponse() {
        var html = loadHtmlFileAndSetMessage(PASSWORD_HTML, "Internal Server Error: password not changed, see karaf.log for details");
        return Response.status(Status.INTERNAL_SERVER_ERROR).entity(html.html()).build();
    }


}
