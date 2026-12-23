package ma.uir.awd.metier;
/** Clés traduisibles par les futures Actions Struts. Pas de message SQL exposé. */
public final class ErreurMetier extends RuntimeException {
    public enum Type { VALIDATION, NOTFOUND, FORBIDDEN, CONFLICT }
    private final Type type;
    private final String champ;
    public ErreurMetier(Type type,String cle,String champ){super(cle);this.type=type;this.champ=champ;}
    public Type getType(){return type;}
    public String getChamp(){return champ;}
    public static ErreurMetier invalide(String champ,String cle){return new ErreurMetier(Type.VALIDATION,cle,champ);}
    public static ErreurMetier absent(String cle){return new ErreurMetier(Type.NOTFOUND,cle,null);}
    public static ErreurMetier interdit(){return new ErreurMetier(Type.FORBIDDEN,"error.forbidden",null);}
    public static ErreurMetier conflit(String cle){return new ErreurMetier(Type.CONFLICT,cle,null);}
}
