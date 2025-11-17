package ar.uba.fi.ingsoft1.product_example.config.security;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.core.context.SecurityContextHolder;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

import ar.uba.fi.ingsoft1.product_example.menu.OrderService;
import ar.uba.fi.ingsoft1.product_example.config.security.JwtUserDetails;
import ar.uba.fi.ingsoft1.product_example.menu.Order;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;


@Component
public class OrderAuthorizationFilter extends OncePerRequestFilter {

    private final OrderService orderService;

    public OrderAuthorizationFilter(OrderService orderService) {
        this.orderService = orderService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (request.getMethod().equals("DELETE") && request.getServletPath().matches("/order/\\d+")) {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !(auth.getPrincipal() instanceof JwtUserDetails jwtUser)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN);
            }

            String path = request.getRequestURI();
            Long id = Long.valueOf(path.substring(path.lastIndexOf('/') + 1));

            Order order = orderService.getOrder(id);
            if (!order.getClientId().equals(jwtUser.id())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN);
            }
        }
        filterChain.doFilter(request, response);
    }
}
