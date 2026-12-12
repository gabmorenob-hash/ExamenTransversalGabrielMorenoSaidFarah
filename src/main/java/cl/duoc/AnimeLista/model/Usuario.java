package cl.duoc.AnimeLista.model;

import java.util.ArrayList;
import java.util.List;

public class Usuario {

    private int id;
    private String alias;
    private String contrasena;
    private double limiteMinutos;
    private List<Obra> obras = new ArrayList<>();

    //Getters
    public int getId() {
        return id;
    }
    public String getAlias() {
        return alias;
    }
    public String getContrasena() {
        return contrasena;
    }
    public double getLimiteMinutos() {
        return limiteMinutos;
    }
    public List<Obra> getObras() {
        return obras;
    }

    //Setters
    public void setId(int id) {
        if (id < 0){
            throw new IllegalArgumentException("Id invalido");
        }
        this.id = id;
    }
    public void setAlias(String alias) {
        if (alias == null || alias.trim().isEmpty()){
            throw new IllegalArgumentException("Codigo invalido");
        }
        this.alias = alias;
    }
    public void setContrasena(String contrasena) {
        if (contrasena.length() < 8 || contrasena.trim().isEmpty() || contrasena.length() > 15){
            throw new IllegalArgumentException("contraseña invalida");
        }
        this.contrasena = contrasena;
    }
    public void setLimiteMinutos(double limiteMinutos) {
        if (limiteMinutos < 0 || limiteMinutos > 1000){
            throw new IllegalArgumentException("limite minutos invalida");
        }
        this.limiteMinutos = limiteMinutos;
    }
    public void setObras(List<Obra> obras) {
        if (obras == null) {
            throw new IllegalArgumentException("La lista de obras no puede estar vacía");
        }
        this.obras = obras;
    }


    // Metodos
    public double calcularMinutosTotales() {
        double total = 0;
        for (Obra obra : obras) {
            total += obra.calcularDuracion();
        }
        return total;
    }
    public boolean puedeAgregarObra(Obra obra) {
        if (obra == null) {
            throw new IllegalArgumentException("La obra no puede ser nula");
        }
        return (calcularMinutosTotales() + obra.calcularDuracion()) <= limiteMinutos;
    }
    public void agregarObra(Obra obra) {
        if (!puedeAgregarObra(obra)) {
            throw new IllegalStateException("Se supera el limite de minutos del usuario");
        }
        obras.add(obra);
    }


}
