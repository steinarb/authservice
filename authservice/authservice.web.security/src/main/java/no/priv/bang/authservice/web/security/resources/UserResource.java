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

import java.io.IOException;
import jakarta.inject.Inject;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.FormElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import no.priv.bang.authservice.definitions.AuthserviceException;
import no.priv.bang.osgiservice.users.User;
import no.priv.bang.osgiservice.users.UserManagementService;

@Path("/user")
public class UserResource extends LoggedInUserResource {
    private Logger logger = LoggerFactory.getLogger(UserResource.class);

    String htmlFile = "web/user.html";

    @Inject
    UserManagementService useradmin;

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response get() {
        try {
            var loggedInUser = findLoggedInUser(useradmin);
            if (!loggedInUser.isPresent()) {
                return Response.status(Response.Status.UNAUTHORIZED).build();
            }

            var html = loadHtmlFileAndFillForm(loggedInUser.get());
            return Response.ok().entity(html.html()).build();
        } catch (AuthserviceException e) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        } catch (Exception e) {
            var message = "Failed to get the user information form";
            logger.error(message, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(message).build();
        }
    }

    @POST
    @Produces(MediaType.TEXT_HTML)
    public Response submit(@FormParam("email") String email, @FormParam("firstname") String firstname, @FormParam("lastname") String lastname) {
        try {
            var loggedInUser = findLoggedInUser(useradmin);
            if (!loggedInUser.isPresent()) {
                return Response.status(Response.Status.UNAUTHORIZED).build();
            }

            var userid = loggedInUser.get().userid();
            var username = loggedInUser.get().username();
            var userWithValuesFromForm = User.with()
                .userid(userid)
                .username(username)
                .email(email)
                .firstname(firstname)
                .lastname(lastname)
                .build();
            var updatedUsers = useradmin.modifyUser(userWithValuesFromForm);
            var updatedUser = updatedUsers.stream().filter(u -> userid == u.userid()).findFirst();
            if (!updatedUser.isPresent()) {
                var message = String.format("Updated user not found, userid: %d  username: %s", userid, username);
                logger.error(message);
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(message).build();
            }

            var html = loadHtmlFileAndFillForm(updatedUser.get());
            setMessage(html, "Modifications successfully saved");
            return Response.ok().entity(html.html()).build();
        } catch (AuthserviceException e) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        } catch (Exception e) {
            var message = "Failed to update the user data";
            logger.error(message, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(message).build();
        }
    }

    FormElement fillFormValues(Document html, String email, String firstname, String lastname) {
        var form = (FormElement) html.getElementsByTag("form").get(0);
        var emailInput = form.select("input[id=email]");
        emailInput.val(email);
        var firstnameInput = form.select("input[id=firstname]");
        firstnameInput.val(firstname);
        var lastnameInput = form.select("input[id=lastname]");
        lastnameInput.val(lastname);

        return form;
    }

    private Document loadHtmlFileAndFillForm(User user) throws IOException {
        try (var body = getClass().getClassLoader().getResourceAsStream(htmlFile)) {
            var html = Jsoup.parse(body, "UTF-8", "");
            fillFormValues(html, user.email(), user.firstname(), user.lastname());
            return html;
        }
    }

    static void setMessage(Document html, String message) {
        var banner = html.select("p[id=messagebanner]").get(0);
        banner.text(message);
    }

}
