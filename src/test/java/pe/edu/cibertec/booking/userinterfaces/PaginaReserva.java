package pe.edu.cibertec.booking.userinterfaces;

import net.serenitybdd.screenplay.targets.Target;

public class PaginaReserva {

    private static final String TARJETA = "//div[contains(@class,'booking-card')]";
    public static final Target TITULO_HABITACION = Target.the("titulo de habitacion")
            .locatedBy("//h1[contains(normalize-space(),'Room')]");
    public static final Target BOTON_INICIAR_RESERVA = Target.the("boton Reserve Now")
            .locatedBy("#doReservation");
    public static final Target NOMBRE = Target.the("campo nombre")
            .locatedBy("//input[@name='firstname']");
    public static final Target APELLIDO = Target.the("campo apellido")
            .locatedBy("//input[@name='lastname']");
    public static final Target CORREO = Target.the("campo correo")
            .locatedBy("//input[@name='email']");
    public static final Target TELEFONO = Target.the("campo telefono")
            .locatedBy("//input[@name='phone']");

    public static Target BOTON_CONFIRMAR_RESERVA = Target.the("boton Reserve Now del formulario")
            .locatedBy("//button[normalize-space()='Reserve Now' and not(@id)]");

    public static final Target TOTAL = Target.the("Total a pagar")
            .locatedBy("//div[contains(@class, 'fw-bold')] [span[normalize-space()='Total']]/span[2]");

    public static final Target TITULO_CONFIRMACION = Target.the("titulo de confirmacion")
            .locatedBy(TARJETA + "//h2[normalize-space()='Booking Confirmed']");

    public static final Target FECHAS_CONFIRMADAS = Target.the("fechas confirmadas")
            .locatedBy(TARJETA + "//p/strong");

    public static Target ERRORES = Target.the("errores de la reserva")
            .locatedBy(".booking-card .alert-danger li");



}
