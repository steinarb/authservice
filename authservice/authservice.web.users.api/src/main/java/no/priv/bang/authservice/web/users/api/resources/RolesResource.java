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
import no.priv.bang.osgiservice.users.Role;
import no.priv.bang.osgiservice.users.RolePermissions;
import no.priv.bang.osgiservice.users.UserManagementService;

@Path("")
@Produces(MediaType.APPLICATION_JSON)
@RequiresUser
@RequiresRoles("useradmin")
public class RolesResource extends ResourceBase {
    private Logger logger = LoggerFactory.getLogger(RolesResource.class);

    @Inject
    UserManagementService usermanagement;

    @GET
    @Path("/roles")
    public List<Role> getRoles() {
        try {
            return usermanagement.getRoles();
        } catch (AuthserviceException e) {
            var message = "Failed to get roles";
            logger.error(message, e);
            throw new InternalServerErrorException(message);
        }
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/role/modify")
    public List<Role> modifyRole(Role role) {
        try {
            return usermanagement.modifyRole(role);
        } catch (AuthserviceException e) {
            var message = String.format("Failed to modify role %s", role.rolename());
            logger.error(message, e);
            throw new InternalServerErrorException(message + SEE_LOG_FILE_FOR_DETAILS);
        }
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/role/add")
    public List<Role> addRole(Role role) {
        try {
            return usermanagement.addRole(role);
        } catch (AuthserviceException e) {
            var message = String.format("Failed to add role %s", role.rolename());
            logger.error(message, e);
            throw new InternalServerErrorException(message + SEE_LOG_FILE_FOR_DETAILS);
        }
    }

    @GET
    @Path("/roles/permissions")
    public Map<String, List<Permission>> getRolesPermissions() {
        try {
            return usermanagement.getRolesPermissions();
        } catch (AuthserviceException e) {
            var message = "Failed to get all role to permission mappings";
            logger.error(message, e);
            throw new InternalServerErrorException(message + SEE_LOG_FILE_FOR_DETAILS);
        }
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/role/addpermissions")
    public Map<String, List<Permission>> addRolePermissions(RolePermissions rolepermissions) {
        try {
            return usermanagement.addRolePermissions(rolepermissions);
        } catch (AuthserviceException e) {
            var message = String.format("Failed to add permissions to role %s", rolepermissions.role().rolename());
            logger.error(message, e);
            throw new InternalServerErrorException(message + SEE_LOG_FILE_FOR_DETAILS);
        }
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/role/removepermissions")
    public Map<String, List<Permission>> removeRolePermissions(RolePermissions rolepermissions) {
        try {
            return usermanagement.removeRolePermissions(rolepermissions);
        } catch (AuthserviceException e) {
            var message = String.format("Failed to remove permissions from role %s", rolepermissions.role().rolename());
            logger.error(message, e);
            throw new InternalServerErrorException(message + SEE_LOG_FILE_FOR_DETAILS);
        }
    }

}
