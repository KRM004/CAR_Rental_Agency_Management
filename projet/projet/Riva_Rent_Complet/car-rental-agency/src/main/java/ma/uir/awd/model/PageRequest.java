package ma.uir.awd.model;
public record PageRequest(int offset, int limite) {
    public static final PageRequest PREMIERE = new PageRequest(0,25);
    public PageRequest {
        if(offset<0 || limite<1 || limite>100) throw new IllegalArgumentException("Pagination invalide (1 à 100)");
    }
}
