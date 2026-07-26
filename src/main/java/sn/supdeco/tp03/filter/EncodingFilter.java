package sn.supdeco.tp03.filter;

import javax.servlet.*;
import java.io.IOException;

/**
 * Filtre garantissant que toutes les requetes/reponses de l'application
 * utilisent l'encodage UTF-8 (indispensable pour les prenoms accentues
 * comme Ibrahima, Aissatou, etc.).
 */
public class EncodingFilter implements Filter {

    private String encoding = "UTF-8";

    @Override
    public void init(FilterConfig filterConfig) {
        String param = filterConfig.getInitParameter("encoding");
        if (param != null && !param.trim().isEmpty()) {
            this.encoding = param;
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding(encoding);
        response.setCharacterEncoding(encoding);
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // rien a nettoyer
    }
}
