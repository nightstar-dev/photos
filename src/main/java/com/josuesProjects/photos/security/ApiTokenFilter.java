package com.josuesProjects.photos.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.Map;


@Component
public class ApiTokenFilter extends OncePerRequestFilter {
    private final Map<String,String> tokens;
    public ApiTokenFilter(@Value("${photos.tokens}") String value) {
        Map<String,String> entries=new LinkedHashMap<>();
        for(String entry:value.split(",",-1)) {
            String[] pair=entry.split(":",-1);
            if(pair.length!=2||!pair[0].matches("[A-Za-z0-9_-]{1,80}")||
                !pair[1].matches("[A-Za-z0-9_-]{32,128}")||entries.containsKey(pair[0])||entries.containsValue(pair[1]))
                throw new IllegalArgumentException("Invalid PHOTO_TOKENS configuration");
            entries.put(pair[0],pair[1]);
        }
        tokens=Map.copyOf(entries);
    }
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if ("GET".equals(request.getMethod()) && (path.equals("/") || path.equals("/PhotoUpload.html"))) {
            chain.doFilter(request, response);
            return;
        }
        response.setHeader("Cache-Control", "no-store");
        String token = request.getHeader("X-Nightstar-Token");
        if(token!=null&&token.matches("[A-Za-z0-9_-]{32,128}")) {
            for(var entry:tokens.entrySet()) {
                if(MessageDigest.isEqual(entry.getValue().getBytes(StandardCharsets.UTF_8),token.getBytes(StandardCharsets.UTF_8))) {
                    request.setAttribute("photoOwner",entry.getKey());
                    chain.doFilter(request,response);
                    return;
                }
            }
        }
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
    }
}
