package cat.esliceu.practica1.Controllers;

import cat.esliceu.practica1.model.Draw;
import cat.esliceu.practica1.model.Version;
import cat.esliceu.practica1.service.DrawingService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DrawingController {
    @Autowired
    DrawingService drawingService;

    @GetMapping("/dibuix")
    public String editor(HttpSession session){
        String username = (String) session.getAttribute("username");
        if (username == null){
            return "redirect:/login";
        }
        return "dibuix";
    }

    @PostMapping("/dibuix/save")
    public String repDibuix(@RequestParam(defaultValue = "0") int id, @RequestParam String name, @RequestParam String objects, @RequestParam int objectCount, HttpSession session){
        String username = (String) session.getAttribute("username");
        if(username == null){
            return "redirect:/login";
        }
        drawingService.saveDraw(id,name,objects,objectCount, username);
        return "redirect:/historial";

    }

    // Guardat automàtic des del JavaScript (fetch). Retorna l'id del dibuix.
    @PostMapping("/dibuix/autosave")
    @ResponseBody
    public int autoGuardar(@RequestParam(defaultValue = "0") int id, @RequestParam(defaultValue = "") String name, @RequestParam String objects, @RequestParam int objectCount, HttpSession session){
        String username = (String) session.getAttribute("username");
        if(username == null){
            return 0;
        }
        return drawingService.saveDraw(id, name, objects, objectCount, username);
    }

    @GetMapping("/historial")
    public String historialMeus(HttpSession session, Model model){
        String username = (String) session.getAttribute("username");
        if (username == null){
            return "redirect:/login";
        }
        model.addAttribute("draws", drawingService.getDrawsByUser(username));
        model.addAttribute("filtre", "meus");
        return "historial";
    }

    @GetMapping("/historial/compartits")
    public String historialCompartits(HttpSession session, Model model){
        String username = (String) session.getAttribute("username");
        if (username == null){
            return "redirect:/login";
        }
        model.addAttribute("draws", drawingService.getSharedDraws(username));
        model.addAttribute("filtre", "compartits");
        return "historial";
    }

    @GetMapping("/paperera")
    public String paperera(HttpSession session, Model model){
        String username = (String) session.getAttribute("username");
        if (username == null){
            return "redirect:/login";
        }
        model.addAttribute("draws", drawingService.getTrashedDraws(username));
        model.addAttribute("filtre", "paperera");
        return "historial";
    }

    @PostMapping("/dibuix/{id}/delete")
    public String borrarDibuix(@PathVariable int id, HttpSession session){
        String username = (String) session.getAttribute("username");
        if (username == null){
            return "redirect:/login";
        }
        drawingService.deleteDraw(id,username);
        return "redirect:/historial";
    }

    @PostMapping("/dibuix/{id}/restaurar")
    public String restaurar(@PathVariable int id, HttpSession session){
        String username = (String) session.getAttribute("username");
        if (username == null){
            return "redirect:/login";
        }
        drawingService.restaurar(id, username);
        return "redirect:/paperera";
    }

    @PostMapping("/dibuix/{id}/eliminar")
    public String eliminarDefinitivament(@PathVariable int id, HttpSession session){
        String username = (String) session.getAttribute("username");
        if (username == null){
            return "redirect:/login";
        }
        drawingService.eliminarDefinitivament(id, username);
        return "redirect:/paperera";
    }

    @PostMapping("/dibuix/{id}/copiar")
    public String copiar(@PathVariable int id, HttpSession session){
        String username = (String) session.getAttribute("username");
        if (username == null){
            return "redirect:/login";
        }
        int nouId = drawingService.copiar(id, username);
        if (nouId == 0) return "redirect:/historial";
        return "redirect:/dibuix/" + nouId;
    }

    @PostMapping("/dibuix/{id}/versio/{versionId}/recuperar")
    public String recuperarVersio(@PathVariable int id, @PathVariable int versionId, HttpSession session){
        String username = (String) session.getAttribute("username");
        if (username == null){
            return "redirect:/login";
        }
        drawingService.recuperarVersio(id, versionId, username);
        return "redirect:/dibuix/" + id;
    }

    @PostMapping("/dibuix/{id}/compartir")
    public String compartir(@PathVariable int id, @RequestParam String usuari, @RequestParam String permis, HttpSession session, RedirectAttributes redirect){
        String username = (String) session.getAttribute("username");
        if (username == null){
            return "redirect:/login";
        }
        String error = drawingService.compartir(id, username, usuari, permis);
        if (error != null){
            redirect.addFlashAttribute("message", error);
        }
        return "redirect:/dibuix/" + id;
    }

    @PostMapping("/dibuix/{id}/treure")
    public String treureCompartir(@PathVariable int id, @RequestParam String usuari, HttpSession session){
        String username = (String) session.getAttribute("username");
        if (username == null){
            return "redirect:/login";
        }
        drawingService.treureCompartir(id, username, usuari);
        return "redirect:/dibuix/" + id;
    }

    @PostMapping("/dibuix/{id}/public")
    public String canviarPublic(@PathVariable int id, @RequestParam(defaultValue = "false") boolean esPublic, HttpSession session){
        String username = (String) session.getAttribute("username");
        if (username == null){
            return "redirect:/login";
        }
        drawingService.canviarPublic(id, username, esPublic);
        return "redirect:/dibuix/" + id;
    }

    @GetMapping("/dibuix/{id}")
    public String editarVeureDibuix(@PathVariable int id, @RequestParam(defaultValue = "0") int versio, HttpSession session, Model model){
        String username = (String) session.getAttribute("username");
        if (username == null){
            return "redirect:/login";
        }
        Draw draw = drawingService.getDraw(id);
        if (!drawingService.potVeure(draw, username)) return "redirect:/historial";

        boolean propietari = drawingService.esPropietari(draw, username);
        boolean potEditar = drawingService.potEscriure(draw, username);

        // Si es demana una versió anterior, es mostra aquesta en mode lectura
        Version versioVista = null;
        if (versio != 0) {
            versioVista = drawingService.getVersion(versio);
            if (versioVista != null && versioVista.getDrawingId() == id) {
                draw.setObjects(versioVista.getObjects());
                potEditar = false;
            } else {
                versioVista = null;
            }
        }

        model.addAttribute("draw", draw);
        model.addAttribute("propietari", propietari);
        model.addAttribute("potEditar", potEditar);
        model.addAttribute("potEscriure", drawingService.potEscriure(draw, username));
        model.addAttribute("versioVista", versioVista);
        model.addAttribute("versions", drawingService.getVersions(id));
        if (propietari) {
            model.addAttribute("shares", drawingService.getShares(id));
        }
        return "dibuix";
    }
}
