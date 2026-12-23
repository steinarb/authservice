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

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import org.apache.shiro.authz.annotation.RequiresRoles;
import org.apache.shiro.authz.annotation.RequiresUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import no.priv.bang.authservice.definitions.AuthserviceException;
import no.priv.bang.osgiservice.users.Permission;
import no.priv.bang.osgiservice.users.UserManagementService;

@Path("")
@Produces(MediaType.APPLICATION_JSON)
@RequiresUser
@RequiresRoles("useradmin")
public class PermissionsResource extends ResourceBase {
    private Logger logger = LoggerFactory.getLogger(PermissionsResource.class);

    @Inject
    UserManagementService usermanagement;

    @GET
    @Path("/permissions")
    public List<Permission> getPermissions() {
        try {
            return usermanagement.getPermissions();
        } catch (AuthserviceException e) {
            var message = "User management service failed to get the list of permissions";
            logger.error(message, e);
            throw new InternalServerErrorException(message + SEE_LOG_FILE_FOR_DETAILS);
        }
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/permission/modify")
    public List<Permission> modifyPermission(Permission permission) {
        try {
            return usermanagement.modifyPermission(permission);
        } catch (AuthserviceException e) {
            var message = String.format("User management service failed to modify permission %s", permission.permissionname());
            logger.error(message, e);
            throw new InternalServerErrorException(message + SEE_LOG_FILE_FOR_DETAILS);
        }
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/permission/add")
    public List<Permission> addPermission(Permission permission) {
        try {
            return usermanagement.addPermission(permission);
        } catch (AuthserviceException e) {
            var message = String.format("User management service failed to add permission %s", permission.permissionname());
            logger.error(message, e);
            throw new InternalServerErrorException(message + SEE_LOG_FILE_FOR_DETAILS);
        }
    }

}
