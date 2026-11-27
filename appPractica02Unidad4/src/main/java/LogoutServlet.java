import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
//@WebServlet (name ="LogoutServlet", urlPattern = "/LogoutServlet" )
public class LogoutServlet extends HttpServlet {
  protected void  processRequest (HttpServletRequest request, HttpServletResponse response)
  throws   ServletException, IOException {
    // 1. Obtener la sesión si existe, sin instanciar una nueva
    HttpSession sesion = request.getSession(false);
    if (sesion != null) {
      // 2. Invalidar y destruir los atributos en el servidor
      sesion.invalidate();
    }
    // 3. Redirigir a la pantalla de acceso
    response.sendRedirect(
      "index.jsp"
    );
  }
  @Override
  protected void   doGet(HttpServletRequest request, HttpServletResponse response)
  throws   ServletException, IOException {
      processRequest(request, response);
  }
  
  @Override
  protected void doPost    (HttpServletRequest request, HttpServletResponse response)
  throws   ServletException, IOException {
    processRequest(request, response);
  }
}