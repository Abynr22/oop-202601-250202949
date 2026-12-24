package id.ac.upb.asetpinjam.api.laporan;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Minggu 13: laporan memakai stream. */
@RestController
@RequestMapping("/api/laporan")
public class LaporanController {

    private final AsetRepository repository;

    public LaporanController(AsetRepository repository) {
        this.repository = repository;
    }

    /**
     * Jumlah aset per jenis, mis. {"LAPTOP":1,"RUANG":2}. Jenis yang belum punya aset tidak muncul.
     * Stream mengelompokkan menurut nama jenis (groupingBy) lalu menghitungnya (counting);
     * TreeMap menjaga urutan kunci tetap (alfabet) agar keluarannya stabil.
     */
    @GetMapping("/aset-per-jenis")
    public Map<String, Long> asetPerJenis() {
        return repository.semua().stream()
                .collect(Collectors.groupingBy(a -> a.getJenis().name(), TreeMap::new, Collectors.counting()));
    }
}