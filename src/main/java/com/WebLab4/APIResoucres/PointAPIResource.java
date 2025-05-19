package com.WebLab4.APIResoucres;

import com.WebLab4.APIResoucres.beans.HitRatio;
import com.WebLab4.APIResoucres.beans.HitStatistics;
import com.WebLab4.APIResoucres.beans.mbeans.HitRatioMXBean;
import com.WebLab4.APIResoucres.beans.mbeans.HitStatisticsMXBean;
import com.WebLab4.JWT.JWTUtil;
import com.WebLab4.database.databaseServices.PointService;
import com.WebLab4.database.databaseServices.UserService;
import com.WebLab4.database.models.Point;
import com.WebLab4.database.models.User;
import com.WebLab4.requestTemplates.PointRequest;
import com.WebLab4.responseTemplates.PointResponseTemplate;
import com.WebLab4.utils.AreaFucntions;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import javax.management.MBeanServer;
import javax.management.ObjectName;
import java.lang.management.ManagementFactory;
import java.util.List;

@Path("/point")
public class PointAPIResource {
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    private static final HitStatistics hitStats = new HitStatistics();
    private static final HitRatio hitRatio = new HitRatio(hitStats);

    static {
        try {
            MBeanServer mBeanServer = ManagementFactory.getPlatformMBeanServer();
            mBeanServer.registerMBean(hitStats, new ObjectName("com.WebLab4:type=HitStatistics"));
            mBeanServer.registerMBean(hitRatio, new ObjectName("com.WebLab4:type=HitRatio"));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    @EJB
    PointService pointService;

    @EJB
    UserService userService;

    @POST
    @Path("/add")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addPoint(PointRequest request, @HeaderParam("Authorization") String auth_token) {

        System.out.println(request.getX());
        System.out.println(request.getY());
        System.out.println(request.getR());

        if (auth_token == null || !auth_token.startsWith("Bearer "))
            return Response.status(Response.Status.UNAUTHORIZED).entity("Invalid or missing Authorization header").build();

        String token = auth_token.substring(7);

        if (!JWTUtil.validateToken(token))
            return Response.status(Response.Status.UNAUTHORIZED).entity("Invalid token").build();

        String username = JWTUtil.getUsernameFromToken(token);
        User owner = userService.findByUsername(username);

        if (owner == null)
            return Response.status(Response.Status.UNAUTHORIZED).entity("User not found").build();

        boolean hitResult = AreaFucntions.hitCheck(request.getX(), request.getY(), request.getR());
        ////////////////////////////
        hitStats.addPoint(hitResult);
        ////////////////////////////
        pointService.add(new Point(request.getX(), request.getY(), request.getR(), hitResult, owner));

        return Response.status(Response.Status.CREATED).entity(hitResult).build();
    }

    @GET
    @Path("/getUserPoints")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getUserPoints(@HeaderParam("Authorization") String auth_token) {

        if (auth_token == null || !auth_token.startsWith("Bearer "))
            return Response.status(Response.Status.UNAUTHORIZED).entity("Invalid or missing Authorization header").build();

        String token = auth_token.substring(7);

        if (!JWTUtil.validateToken(token))
            return Response.status(Response.Status.UNAUTHORIZED).entity("Invalid token").build();

        String username = JWTUtil.getUsernameFromToken(token);
        User owner = userService.findByUsername(username);

        if (owner == null)
            return Response.status(Response.Status.UNAUTHORIZED).entity("User not found").build();

        List<Point> points = pointService.getAllPointsByUsername(username);

        List<PointResponseTemplate> response = points.stream()
                .map(point -> new PointResponseTemplate(
                        point.getX(),
                        point.getY(),
                        point.getR(),
                        point.isResult(),
                        point.getUser().getUsername()
                )).toList();

        return Response.status(Response.Status.OK).entity(response).build();
    }
}
