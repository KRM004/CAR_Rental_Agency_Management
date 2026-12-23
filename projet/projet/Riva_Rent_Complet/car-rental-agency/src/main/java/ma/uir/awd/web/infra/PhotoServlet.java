package ma.uir.awd.web.infra;
import javax.servlet.http.*;
import java.io.*;
import java.nio.file.NoSuchFileException;
import ma.uir.awd.util.StockagePhotos;
/** Sert uniquement les fichiers JPEG/PNG à clés serveur validées. */
public final class PhotoServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws IOException{
        String path=req.getPathInfo();
        if(path==null||path.length()<2){resp.sendError(404);return;}
        String cle=path.substring(1);
        if(!cle.matches("[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}\\.(jpg|png)")){resp.sendError(404);return;}
        InputStream stream;
        try{stream=StockagePhotos.configure().ouvrir(cle);}catch(IOException e){resp.sendError(404);return;}
        resp.setContentType(cle.endsWith(".png")?"image/png":"image/jpeg");
        resp.setHeader("Cache-Control","public, max-age=86400");
        try(InputStream in=stream){in.transferTo(resp.getOutputStream());}
    }
}
