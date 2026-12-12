package cl.duoc.AnimeLista.model;

public class Anime extends Obra implements Destacable {
    private boolean emisionFinalizada;
    private int episodios;

    //Constructor
    public Anime(String codigo, String nombre, String genero, double calificacion, String estado, int episodios, boolean emisionFinalizada) {
        super(codigo, nombre, genero, calificacion, estado);
        setEpisodios(episodios);
        setEmisionFinalizada(emisionFinalizada);
    }
    //Getters
    public boolean isEmisionFinalizada() {
        return emisionFinalizada;
    }
    public int getEpisodios() {
        return episodios;
    }
    //Setters
    public void setEmisionFinalizada(boolean emisionFinalizada) {
        this.emisionFinalizada = emisionFinalizada;
    }
    public void setEpisodios(int episodios) {
        if (episodios < 0) {
            throw new IllegalArgumentException("Los episodios no puede ser negativo");
        }
        this.episodios = episodios;
    }

    //Metodos
    @Override
    public String getTipo() {
        return "Anime";
    }
    @Override
    public double  calcularDuracion(){
        if (isEmisionFinalizada()){
            return (24*getEpisodios())*1.20;
        }
        return 24 * getEpisodios();
    }

    @Override
    public boolean esObraDestacada(){
        if (getCalificacion() >= 8.5 && "Terminado".equals(getEstado()) && isEmisionFinalizada()){
            return true;
        }
        return false;
    }




}
