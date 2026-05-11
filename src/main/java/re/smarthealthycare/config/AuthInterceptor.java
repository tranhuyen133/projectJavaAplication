package re.smarthealthycare.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

@Component
public class AuthInterceptor implements org.springframework.web.servlet.HandlerInterceptor {

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler
    ) throws Exception {

        String uri = request.getRequestURI();

        Object userId = request.getSession().getAttribute("currentUserId");
        String role = (String) request.getSession().getAttribute("currentUserRole");

        if (uri.startsWith("/css/")
                || uri.startsWith("/js/")
                || uri.startsWith("/images/")
                || uri.equals("/")
                || uri.equals("/login")
                || uri.equals("/register")
                || uri.startsWith("/api/auth/register")) {
            return true;
        }

        if (userId == null || role == null) {
            response.sendRedirect("/login");
            return false;
        }

        if (uri.startsWith("/patient") && !role.equals("PATIENT")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập trang bệnh nhân");
            return false;
        }

        if (uri.startsWith("/doctor") && !role.equals("DOCTOR")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập trang bác sĩ");
            return false;
        }

        if (uri.startsWith("/admin") && !role.equals("ADMIN")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập trang admin");
            return false;
        }

        if (uri.startsWith("/api/patient") && !role.equals("PATIENT")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền gọi API bệnh nhân");
            return false;
        }

        if (uri.startsWith("/api/doctor") && !role.equals("DOCTOR")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền gọi API bác sĩ");
            return false;
        }

        if (uri.startsWith("/api/admin") && !role.equals("ADMIN")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền gọi API admin");
            return false;
        }

        return true;
    }
}