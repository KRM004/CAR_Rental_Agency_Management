package ma.uir.awd.util;
import javax.imageio.*;
import javax.imageio.stream.ImageInputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;

/** Préparation de l'upload Phase 3 : stockage persistant HORS du WAR. */
public final class StockagePhotos {
    private static final int MAX_OCTETS=5*1024*1024;
    private static final long MAX_PIXELS=12_000_000;
    private static final Pattern CLE=Pattern.compile("[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}\\.(jpg|png)");
    private final Path dossier;
    public StockagePhotos(Path dossier){this.dossier=dossier.toAbsolutePath().normalize();}
    public static StockagePhotos configure(){
        String path=System.getenv("AWD_PHOTO_DIR");
        if(path==null||path.isBlank())path=System.getProperty("catalina.base",System.getProperty("user.home"))+"/data/car-rental-photos";
        return new StockagePhotos(Path.of(path));
    }
    public String enregistrer(InputStream input)throws IOException{
        Objects.requireNonNull(input);byte[] donnees=input.readNBytes(MAX_OCTETS+1);
        if(donnees.length==0||donnees.length>MAX_OCTETS)throw new IOException("Taille photo invalide");
        BufferedImage image;String format;
        try(ImageInputStream stream=ImageIO.createImageInputStream(new ByteArrayInputStream(donnees))){
            if(stream==null)throw new IOException("Image illisible");
            Iterator<ImageReader> lecteurs=ImageIO.getImageReaders(stream);
            if(!lecteurs.hasNext())throw new IOException("Image illisible");
            ImageReader lecteur=lecteurs.next();
            try{
                format=lecteur.getFormatName().toLowerCase(Locale.ROOT);
                if(!format.equals("jpeg")&&!format.equals("jpg")&&!format.equals("png"))throw new IOException("JPEG/PNG uniquement");
                lecteur.setInput(stream,true,true);
                int w=lecteur.getWidth(0),h=lecteur.getHeight(0);
                if(w<=0||h<=0||(long)w*h>MAX_PIXELS)throw new IOException("Dimensions image invalides");
                image=lecteur.read(0);
            }finally{lecteur.dispose();}
        }
        boolean png=format.equals("png");
        if(!png&&image.getType()!=BufferedImage.TYPE_INT_RGB){
            BufferedImage rgb=new BufferedImage(image.getWidth(),image.getHeight(),BufferedImage.TYPE_INT_RGB);
            Graphics2D g=rgb.createGraphics();try{g.drawImage(image,0,0,Color.WHITE,null);}finally{g.dispose();}image=rgb;
        }
        Files.createDirectories(dossier);
        String cle=UUID.randomUUID()+(png?".png":".jpg");
        Path temporaire=Files.createTempFile(dossier,"photo-",".tmp");
        try{
            if(!ImageIO.write(image,png?"png":"jpeg",temporaire.toFile()))throw new IOException("Encodage impossible");
            Files.move(temporaire,resoudre(cle),StandardCopyOption.ATOMIC_MOVE);
        }finally{Files.deleteIfExists(temporaire);}
        return cle;
    }
    private Path resoudre(String cle)throws IOException{
        if(cle==null||!CLE.matcher(cle).matches())throw new IOException("Identifiant photo invalide");
        return dossier.resolve(cle);
    }
    public InputStream ouvrir(String cle)throws IOException{return Files.newInputStream(resoudre(cle),LinkOption.NOFOLLOW_LINKS);}
    public void supprimer(String cle)throws IOException{Files.deleteIfExists(resoudre(cle));}
}
