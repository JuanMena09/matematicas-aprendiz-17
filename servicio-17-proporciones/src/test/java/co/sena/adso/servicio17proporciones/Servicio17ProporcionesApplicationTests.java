
package co.sena.adso.servicio17proporciones;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class Servicio17ProporcionesApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    // PRUEBA 1: Regla de tres directa
    @Test
    void reglaDeTresDirecta() throws Exception {
        mockMvc.perform(post("/api/proporciones/regla-de-tres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "a": 3,
                            "b": 4500,
                            "c": 7,
                            "tipo": "DIRECTA"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultado").value(10500.0));
    }

    // PRUEBA 2: Regla de tres inversa
    @Test
    void reglaDeTresInversa() throws Exception {
        mockMvc.perform(post("/api/proporciones/regla-de-tres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "a": 3,
                            "b": 4500,
                            "c": 7,
                            "tipo": "INVERSA"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultado").value(1928.5714));
    }

    // PRUEBA 3: Comprobar redondeo a cuatro decimales
    @Test
    void reglaDeTresRedondeaCuatroDecimales() throws Exception {
        mockMvc.perform(post("/api/proporciones/regla-de-tres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "a": 3,
                            "b": 1,
                            "c": 2,
                            "tipo": "DIRECTA"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultado").value(0.6667));
    }

    // PRUEBA 4: Tipo incorrecto
    @Test
    void rechazaTipoInvalido() throws Exception {
        mockMvc.perform(post("/api/proporciones/regla-de-tres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "a": 3,
                            "b": 4500,
                            "c": 7,
                            "tipo": "OTRO"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("TIPO_INVALIDO"));
    }

    // PRUEBA 5: División por cero
    @Test
    void rechazaDivisionPorCero() throws Exception {
        mockMvc.perform(post("/api/proporciones/regla-de-tres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "a": 0,
                            "b": 4500,
                            "c": 7,
                            "tipo": "DIRECTA"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("DIVISION_POR_CERO"));
    }

    // PRUEBA 6: Reparto proporcional
    @Test
    void repartoProporcional() throws Exception {
        mockMvc.perform(post("/api/proporciones/reparto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "total": 100,
                            "partes": [1, 1, 1]
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.montos[0]").value(34))
                .andExpect(jsonPath("$.montos[1]").value(33))
                .andExpect(jsonPath("$.montos[2]").value(33));
    }

    // PRUEBA 7: Las partes deben ser mayores que cero
    @Test
    void rechazaPartesInvalidas() throws Exception {
        mockMvc.perform(post("/api/proporciones/reparto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "total": 100,
                            "partes": [1, 0, 3]
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("PARTE_INVALIDA"));
    }

    // PRUEBA 8: Total fuera del rango permitido
    @Test
    void rechazaTotalFueraDeRango() throws Exception {
        mockMvc.perform(post("/api/proporciones/reparto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "total": -1,
                            "partes": [1, 2]
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("FUERA_DE_RANGO"));
    }

    // PRUEBA 9: Solicitud incompleta
    @Test
    void rechazaSolicitudIncompleta() throws Exception {
        mockMvc.perform(post("/api/proporciones/regla-de-tres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "a": 3,
                            "b": 4500,
                            "tipo": "DIRECTA"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }
}
