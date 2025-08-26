package demo.src.main.java.com.example.demo;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/f")
public class FileCtrl {

    private final FileService fs;

    public FileCtrl(FileService fs) {
        this.fs = fs;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> upload(@RequestParam String usr, @RequestParam("f") MultipartFile f) {
        try {
            fs.saveFile(usr, f.getOriginalFilename(), f.getBytes());
            return ResponseEntity.ok("File uploaded: " + f.getOriginalFilename());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Upload failed: " + e.getMessage());
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<String>> search(@RequestParam String usr, @RequestParam String term) {
        return ResponseEntity.ok(fs.findFiles(usr, term));
    }

    @GetMapping("/download")
    public ResponseEntity<byte[]> download(@RequestParam String usr, @RequestParam String fn) {
        try {
            byte[] data = fs.getFile(usr, fn);
            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=" + fn)
                    .body(data);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
