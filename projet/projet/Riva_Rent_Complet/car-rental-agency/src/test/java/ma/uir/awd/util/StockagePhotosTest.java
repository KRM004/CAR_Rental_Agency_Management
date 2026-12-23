package ma.uir.awd.util;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.io.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import static org.junit.jupiter.api.Assertions.*;
class StockagePhotosTest {
    @TempDir Path dossier;
    @Test void pngValideEtCheminInvalide()throws IOException{
        StockagePhotos s=new StockagePhotos(dossier);
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(16,16,BufferedImage.TYPE_INT_RGB),"png",out);
        String cle=s.enregistrer(new ByteArrayInputStream(out.toByteArray()));
        try(InputStream r=s.ouvrir(cle)){assertEquals(16,ImageIO.read(r).getWidth());}
        assertThrows(IOException.class,()->s.ouvrir("../secret"));
        assertThrows(IOException.class,()->s.enregistrer(new ByteArrayInputStream("<html>test</html>".getBytes())));
        s.supprimer(cle);
        assertThrows(IOException.class,()->s.ouvrir(cle));
    }
}
