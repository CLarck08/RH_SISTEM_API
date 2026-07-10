package SystemITR.JosueGuinea1A.Departamentos.Controller;

import SystemITR.JosueGuinea1A.Departamentos.DTO.DepartamentosDTO;
import SystemITR.JosueGuinea1A.Departamentos.Service.DepartamentosService;
import SystemITR.JosueGuinea1A.Response.ApiResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/departamento")
public class DepartamentosController {


    //FORMA RECOMENDADA DE INYECTAR UN SERVICIO
    private final DepartamentosService service;

    public DepartamentosController(DepartamentosService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DepartamentosDTO>> nuevoDepartamento(@Valid @RequestBody DepartamentosDTO json){
        try{
            //Creamos un objeto DTO porque el service.insertarDatos retornará un objeto de tipo DepartamentosDTO
            DepartamentosDTO objDTO = service.insertarDatos(json);

            if (objDTO == null){
                log.error("intento de insercion fallido");
                ApiResponse respuesta = new ApiResponse(false,"No se pudo completar el proceso de inserción", json);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta);
            }
            log.info("nuevos datos de departamento ingresados"+ objDTO);
            ApiResponse respuesta = new ApiResponse(true, "Dato ingresado exitosamente", objDTO);
            return ResponseEntity.ok(respuesta);
        }catch (Exception e){
            e.printStackTrace();
            ApiResponse<DepartamentosDTO> respuesta = new ApiResponse<>(false, "Error critico"+ e.getMessage(), null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DepartamentosDTO>>> obtenerDepartamentos(){
        try{
            List<DepartamentosDTO> listaDTO = service.listarTodos();
            if (listaDTO != null){
            ApiResponse<List<DepartamentosDTO>> respuestaExitosa = new ApiResponse<>(true, "Se obtuvieron los datos", listaDTO);

            return ResponseEntity.ok(respuestaExitosa);
            }
            ApiResponse<List<DepartamentosDTO>> resouestanoData = new ApiResponse<>(true, "no hay datos por mostrar", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(resouestanoData);
        }catch (Exception e){
            log.info("No hay departamentos registrados");
            e.printStackTrace();
            ApiResponse<DepartamentosDTO> respuestaError = new ApiResponse<>(false,"No se pudo obtener datos" , null);

            ApiResponse<List<DepartamentosDTO>> respuestaErorr = new ApiResponse<>(false, "No se pudo completar el proceso", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuestaErorr);
        }


    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DepartamentosDTO>> obtenerDepartamentosPorId(@PathVariable Long id){
        try{
            DepartamentosDTO DTO = service.buscarDepartamento(id);
            if (DTO != null ){
               //armar la repsuesta utilizando APIresponse
                ApiResponse<DepartamentosDTO> respuestaExistosa = new ApiResponse<>(true, "Dato encontrado", DTO);
                return ResponseEntity.ok(respuestaExistosa);
            }
            ApiResponse<DepartamentosDTO> noEncontrada = new ApiResponse<>(false, "Datps mp emcpmtradps", null);

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(noEncontrada);

        }catch (Exception e){
            log.info("No hay departamentos registrados");
           e.printStackTrace();
           ApiResponse<DepartamentosDTO> respuestaError = new ApiResponse<>(false,"No se pudo completar la busqueda del id" + id, null);
           return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuestaError);
        }

}


@DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<DepartamentosDTO>> eliminarDepartamento(@PathVariable Long id){
        try{
            //se hace boolean porque la elminacion no retorna datos ademas de la respuesta de si o no se hizo
            boolean respuesta= service.eliminarInfo(id);
            if (respuesta){
                ApiResponse<DepartamentosDTO> respuestaExitosa = new ApiResponse<>(true, "Dato con Id "+ id+"eliminado exitosamente", null);
                return ResponseEntity.status(HttpStatus.NO_CONTENT).body(respuestaExitosa);
            }
        ApiResponse<DepartamentosDTO> respuestaNoRealizado= new ApiResponse<DepartamentosDTO>(false, "EL proceso de eliminacion no se pudo completar", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuestaNoRealizado);
        }
        catch (Exception e){
            //se ponen dos veces los errores porque
            //log es un mensaje que queda registrado en el historial del servidor
            log.info("Error critico, consulte con el administrador");
            e.printStackTrace();
            ApiResponse<DepartamentosDTO> respuestaError = new ApiResponse<>(false,"Error insesperado, consulte con el administrador para solucionar el problema" + id, null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuestaError);

        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DepartamentosDTO>> actualizarDepartamento(
            @PathVariable Long id,
            @Valid @RequestBody DepartamentosDTO dto
    )
    {
       try {
           DepartamentosDTO objdto = service.actualizarInfo(id, dto);
           if (objdto == null) {
               ApiResponse<DepartamentosDTO> respuestaNoRealizada = new ApiResponse<>(false
                       , "no se pudo completar el proceso de actualizacion", null);
               return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuestaNoRealizada);

           }
           //esto se ejecuta cuando el proceso si se completo
           ApiResponse<DepartamentosDTO> respuestaExitosa = new ApiResponse<>(true, "Proceso Completado", objdto);
           return ResponseEntity.ok(respuestaExitosa);
       }
       catch(Exception e){

           log.info("Error critico, consulte con el administrador");
           e.printStackTrace();
           ApiResponse<DepartamentosDTO> respuestaError = new ApiResponse<>(false,"Error insesperado, consulte con el administrador para solucionar el problema" + id, null);
           return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuestaError);

       }
    }
}
