package pe.edu.cibertec.booking.models;

import static java.util.Objects.requireNonNullElse;

public record Huesped(String nombre, String apellido, String correo, String telefono) {

    public Huesped{
        nombre = requireNonNullElse(nombre,"");
        apellido = requireNonNullElse(apellido,"");
        correo = requireNonNullElse(correo,"");
        telefono = requireNonNullElse(telefono,"");
    }

}
