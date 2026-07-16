package com.cpshalom.cpshalom.ApiResponse;

public final class ApiPaths {

    private ApiPaths() {}

    public static final class Auth {
        public static final String BASE = "/auth";
        public static final String LOGIN = "/login";
        public static final String REGISTER = "/register";
    }

    public static final class Recipe {
        public static final String BASE = "/recipe";
        public static final String BY_ID = "/{idRecipe}";
        public static final String CATEGORY = BY_ID + "/category";
        public static final String INGREDIENT = BY_ID + "/ingredient";
        public static final String STEP = BY_ID + "/step";
    }

    public static final class Profile {
        public static final String BASE = "/profile";
    }

    public static final class File {
        public static final String BASE = "/file";
        public static final String SAVE = "/save";
        public static final String UPDATE = "/update/{id}";
    }

    public static final class Paciente {
        public static final String BASE = "/pacientes";
        public static final String BY_ID = "/{id}";
        public static final String BUSCAR = "/buscar";
    }

    public static final class Profesional {
        public static final String BASE = "/profesionales";
        public static final String BY_ID = "/{id}";
        public static final String AGENDA = "/{id}/agenda";
    }

    public static final class Cita {
        public static final String BASE = "/citas";
        public static final String BY_ID = "/{id}";
        public static final String CANCELAR = "/{id}/cancelar";
        public static final String REPROGRAMAR = "/{id}/reprogramar";
        public static final String BY_PROFESIONAL = "/profesional/{idProfesional}";
        public static final String BY_PACIENTE = "/paciente/{idPaciente}";
        public static final String MI_AGENDA = "/mi-agenda";
    }

    public static final class HistoriaClinica {
        public static final String BASE = "/historias";
        public static final String BY_ID = "/{id}";
        public static final String BY_PACIENTE = "/paciente/{idPaciente}";
    }

    public static final class AtencionMedica {
        public static final String BASE = "/atenciones";
        public static final String BY_ID = "/{id}";
        public static final String BY_HISTORIA = "/historia/{idHistoria}";
        public static final String BY_CITA = "/cita/{idCita}";
    }

    public static final class Pago {
        public static final String BASE = "/pagos";
        public static final String BY_ID = "/{id}";
        public static final String BY_ATENCION = "/atencion/{idAtencion}";
    }

    public static final class Servicio {
        public static final String BASE = "/servicios";
        public static final String BY_ID = "/{id}";
    }

    public static final class Usuario {
        public static final String BASE = "/usuarios";
        public static final String BY_ID = "/{id}";
    }

    public static final class DocumentoClinico {
        public static final String BASE = "/historias/{idHistoria}/documentos";
        public static final String BY_ID = "/{idDocumento}";
    }

    public static final class Reporte {
        public static final String BASE = "/reportes";
        public static final String FINANCIERO = "/financiero";
        public static final String FINANCIERO_PDF = "/financiero/pdf";
        public static final String CITAS = "/citas";
    }
}

