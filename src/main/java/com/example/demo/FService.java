package demo.src.main.java.com.example.demo;

import com.google.cloud.storage.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.*;

@Service
public class FService {

    private final Storage st;
    @Value("${app.gcs.bucket}")
    private String bkt;

    public FService(Storage st) {
        this.st = st;
    }

    public List<Map<String, Object>> srch(String usr, String term) {
        String pfx = usr + "/";
        Page<Blob> bs = st.list(bkt, Storage.BlobListOption.prefix(pfx));
        List<Map<String, Object>> lst = new ArrayList<>();
        for (Blob b : bs.iterateAll()) {
            String fn = b.getName().substring(pfx.length());
            if (fn.contains(term)) {
                lst.add(Map.of("fn", fn, "sz", b.getSize()));
            }
        }
        return lst;
    }

    public Map<String, Object> dwn(String usr, String fn) {
        String key = usr + "/" + fn;
        Blob b = st.get(bkt, key);
        if (b == null) throw new RuntimeException("nf");
        return Map.of(
                "res", new InputStreamResource(new ByteArrayInputStream(b.getContent())),
                "fn", fn,
                "type", MediaType.parseMediaType(b.getContentType() == null ? "application/octet-stream" : b.getContentType())
        );
    }

    public void upl(String usr, MultipartFile f) {
        String key = usr + "/" + f.getOriginalFilename();
        try {
            BlobId id = BlobId.of(bkt, key);
            BlobInfo info = BlobInfo.newBuilder(id).setContentType(f.getContentType()).build();
            st.create(info, f.getBytes());
        } catch (IOException e) {
            throw new RuntimeException("up err");
        }
    }
}
