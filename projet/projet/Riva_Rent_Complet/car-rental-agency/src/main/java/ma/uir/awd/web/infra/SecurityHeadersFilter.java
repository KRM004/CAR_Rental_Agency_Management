package ma.uir.awd.web.infra;
import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
public final class SecurityHeadersFilter implements Filter {
    public void init(FilterConfig config){}
    public void destroy(){}
    public void doFilter(ServletRequest request,ServletResponse response,FilterChain chain)throws IOException,ServletException{
        request.setCharacterEncoding("UTF-8");
        HttpServletResponse r=(HttpServletResponse)response;
        r.setCharacterEncoding("UTF-8");
        r.setHeader("X-Content-Type-Options","nosniff");
        r.setHeader("X-Frame-Options","DENY");
        r.setHeader("Referrer-Policy","same-origin");
        r.setHeader("Content-Security-Policy","default-src 'self'; img-src 'self' data:; script-src 'self'; style-src 'self' 'unsafe-inline'; object-src 'none'; base-uri 'self'; frame-ancestors 'none'; form-action 'self'");
        chain.doFilter(request,response);
    }
}
