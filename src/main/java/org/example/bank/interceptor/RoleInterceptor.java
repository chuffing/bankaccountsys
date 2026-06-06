package org.example.bank.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.bank.annotation.RequireRole;
import org.example.bank.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import tools.jackson.databind.ObjectMapper;

import java.util.Arrays;

@Component
@RequiredArgsConstructor
public class RoleInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        // 如果这次请求对应的不是 Controller 方法，就直接放行。比如某些静态资源、框架内部请求，不需要做角色判断。
        if(!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        // 检查当前接口方法上有没有@RequireRole注解
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);

        if(requireRole == null) {
            return true;
        }

        Object roleObj = request.getAttribute("role");

        if(roleObj == null) {
            writeError(response, "无法获取用户角色，请重新登录");
            return false;
        }

        String currentRole = roleObj.toString();
        String[] allowedRoles = requireRole.value();

        boolean hasPermission = Arrays.asList(allowedRoles).contains(currentRole);

        if (!hasPermission) {
            writeError(response, "权限不足，无法访问");
            return false;
        }

        return true;
    }

    private void writeError(HttpServletResponse response, String message) throws Exception {
        response.setStatus(403);
        response.setContentType("application/json;charset=UTF-8");
        objectMapper.writeValue(response.getWriter(), Result.fail(message));
    }
}


