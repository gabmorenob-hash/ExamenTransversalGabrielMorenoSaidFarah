package cl.duoc.AnimeLista.model;

public class Pelicula extends Obra implements Destacable {
    private int duracion;
    private int anio;


    //Constructor
    public Pelicula(String codigo, String nombre, String genero, double calificacion, String estado, int duracion, int anio) {
        super(codigo, nombre, genero, calificacion, estado);
        setDuracion(duracion);
        setAnio(anio);
    }
    //Getters
    public int getDuracion() {
        return duracion;
    }
    public int getAnio() {
        return anio;
    }
    //Setters
    public void setDuracion(int duracion) {
        if (duracion < 40|| duracion > 240 ){
            throw new IllegalArgumentException("Duracion no valido");
        }
        this.duracion = duracion;
    }
    public void setAnio(int anio) {
        if (anio < 1960 || anio > 2027) {
            throw new IllegalArgumentException("El año debe estar entre 1960 y 2027");
        }
        this.anio = anio;
    }


    //Metodos
    @Override
    public String getTipo() {
        return "Pelicula";
    }
    @Override
    public double  calcularDuracion(){
        if (getAnio() < 2010 || getAnio() >= 2020){
            return getDuracion() * 1.15;
        }
        return getDuracion();
    }
    @Override
    public boolean esObraDestacada(){
        if (getCalificacion() >= 8.5 && "Terminado".equals(getEstado())){
            return true;
        }
        return false;
    }




}
