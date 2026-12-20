package jp.co.monocrea.resource;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jp.co.monocrea.dto.ErrorDto;
import jp.co.monocrea.dto.PageDto;
import jp.co.monocrea.entity.User;
import jp.co.monocrea.service.UserService;

@Path("/users")
public class UserResource {

  private final UserService userService;

  public UserResource(UserService userService) {
    this.userService = userService;
  }

  @GET
  @Path("/{id}")
  public Response getOne(@PathParam("id") Long id) {
    User user = userService.getUserById(id);
    if (user == null) {
      ErrorDto error = new ErrorDto("Not Found");
      return Response.status(Status.NOT_FOUND).entity(error).build();
    } else {
      return Response.ok(user).build();
    }
  }

  @GET
  public Response search(
      @QueryParam("_sort") String sort,
      @QueryParam("_page") Integer page,
      @QueryParam("_per_page") Integer perPage,
      @QueryParam("id") Long id,
      @QueryParam("name") String name) {
    PageDto<User> result = userService.search(sort, page, perPage, id, name);

    if (page == null || result.getData().isEmpty()) {
      return Response.ok(result.getData()).build();
    }

    return Response.ok(result).build();
  }
}
