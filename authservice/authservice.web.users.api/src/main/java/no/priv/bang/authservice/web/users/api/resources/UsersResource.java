package no.priv.bang.authservice.web.users.api.resources;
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

import java.util.List;
import java.util.Map;

import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import org.apache.shiro.authz.annotation.RequiresRoles;
import org.apache.shiro.authz.annotation.RequiresUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import no.priv.bang.authservice.definitions.AuthserviceException;
import no.priv.bang.authservice.definitions.AuthservicePasswordEmptyException;
import no.priv.bang.authservice.definitions.AuthservicePasswordsNotIdenticalException;
import no.priv.bang.osgiservice.users.Role;
import no.priv.bang.osgiservice.users.User;
import no.priv.bang.osgiservice.users.UserAndPasswords;
import no.priv.bang.osgiservice.users.UserManagementService;
import no.priv.bang.osgiservice.users.UserRoles;

@Path("")
@Produces(MediaType.APPLICATION_JSON)
@RequiresUser
@RequiresRoles("useradmin")
public class UsersResource extends ResourceBase {
    private Logger logger = LoggerFactory.getLogger(RolesResource.class);

    @Inject
    UserManagementService usermanagement;

    @GET
    @Path("/users")
    public List<User> getUsers() {
        try {
            return usermanagement.getUsers();
        } catch (AuthserviceException e) {
            logger.error("User management service failed to fetch the list of all user in the database", e);
            throw new InternalServerErrorException("Failed to retrieve the list of users. See the log for details");
        }
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/user/modify")
    public List<User> modifyUser(User user) {
        try {
            return usermanagement.modifyUser(user);
        } catch (AuthserviceException e) {
            var message = String.format("User management service failed to modify user %s", user.username());
            logger.error(message, e);
            throw new InternalServerErrorException(message + SEE_LOG_FILE_FOR_DETAILS);
        }
    }

    @GET
    @Path("/user/unlock/{username}")
    public List<User> unlockUser(@PathParam("username") String username) {
        try {
            return usermanagement.unlockUser(username);
        } catch (AuthserviceException e) {
            var message = String.format("User management service failed to unlock user %s", username);
            logger.error(message, e);
            throw new InternalServerErrorException(message + SEE_LOG_FILE_FOR_DETAILS);
        }
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/passwords/update")
    public List<User> updatePassword(UserAndPasswords passwords) {
        try {
            return usermanagement.updatePassword(passwords);
        } catch (AuthservicePasswordsNotIdenticalException e) {
            var message = String.format("Password update failure for user %s: Passwords not identical", passwords.user().username());
            logger.error(message, e);
            throw new BadRequestException(message);
        } catch (AuthservicePasswordEmptyException e) {
            var message = String.format("Password update failure for user %s: Passwords is empty", passwords.user().username());
            logger.error(message, e);
            throw new BadRequestException(message);
        } catch (AuthserviceException e) {
            var message = String.format("Password update failure for user %s: internal server error", passwords.user().username());
            logger.error(message, e);
            throw new InternalServerErrorException(message + ". See log file for details!");
        }
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/user/add")
    public List<User> addUser(UserAndPasswords passwords) {
        try {
            return usermanagement.addUser(passwords);
        } catch (AuthservicePasswordsNotIdenticalException e) {
            var message = String.format("Failed to add new user %s: Passwords not identical", passwords.user().username());
            logger.error(message, e);
            throw new BadRequestException(message);
        } catch (AuthservicePasswordEmptyException e) {
            var message = String.format("Failed to add new user %s: Passwords is empty", passwords.user().username());
            logger.error(message, e);
            throw new BadRequestException(message);
        } catch (AuthserviceException e) {
            var message = String.format("Failed to add new user %s: internal server error", passwords.user().username());
            logger.error(message, e);
            throw new InternalServerErrorException(message + ". See log file for details!");
        }
    }

    @GET
    @Path("/users/roles")
    public Map<String, List<Role>> getUserRoles() {
        try {
            return usermanagement.getUserRoles();
        } catch (AuthserviceException e) {
            var message = "User management service failed to retrieve the user to roles mappings";
            logger.error(message, e);
            throw new InternalServerErrorException(message + SEE_LOG_FILE_FOR_DETAILS);
        }
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/user/addroles")
    public Map<String, List<Role>> addUserRole(UserRoles userroles) {
        try {
            return usermanagement.addUserRoles(userroles);
        } catch (AuthserviceException e) {
            var message = String.format("User management service failed add roles to user %s", userroles.user().username());
            logger.error(message, e);
            throw new InternalServerErrorException(message + SEE_LOG_FILE_FOR_DETAILS);
        }
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/user/removeroles")
    public Map<String, List<Role>> removeUserRole(UserRoles userroles) {
        try {
            return usermanagement.removeUserRoles(userroles);
        } catch (AuthserviceException e) {
            var message = String.format("User management service failed remove roles to user %s", userroles.user().username());
            logger.error(message, e);
            throw new InternalServerErrorException(message + SEE_LOG_FILE_FOR_DETAILS);
        }
    }

}
