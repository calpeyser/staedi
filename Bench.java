import io.xlate.edi.stream.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class Bench {
    public static void main(String[] args) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("ISA*00*          *00*          *ZZ*SENDER         *ZZ*RECEIVER       *200101*1253*^*00501*000000001*0*P*:~");
        sb.append("GS*PO*SENDER*RECEIVER*20200101*1253*1*X*005010~");
        int tx = 20000;
        for (int t = 1; t <= tx; t++) {
            String cn = String.format("%04d", t);
            sb.append("ST*850*").append(cn).append("~");
            sb.append("BEG*00*SA*PO").append(t).append("**20200101~");
            for (int i = 0; i < 8; i++) sb.append("PO1*").append(i).append("*10*EA*9.99**VP*SKU").append(i).append("~");
            sb.append("CTT*8~");
            sb.append("SE*12*").append(cn).append("~");
        }
        sb.append("GE*").append(tx).append("*1~IEA*1*000000001~");
        byte[] data = sb.toString().getBytes(StandardCharsets.US_ASCII);
        EDIInputFactory f = EDIInputFactory.newFactory();
        int warm = Integer.getInteger("warm", 5), runs = Integer.getInteger("runs", 10);
        long[] times = new long[runs]; long events = 0; int errors = 0;
        for (int r = 0; r < warm + runs; r++) {
            long t0 = System.nanoTime(); events = 0; errors = 0;
            try (EDIStreamReader rd = f.createEDIStreamReader(new ByteArrayInputStream(data))) {
                while (rd.hasNext()) { EDIStreamEvent e = rd.next(); events++; if (e == EDIStreamEvent.SEGMENT_ERROR || e == EDIStreamEvent.ELEMENT_DATA_ERROR || e == EDIStreamEvent.ELEMENT_OCCURRENCE_ERROR) errors++; }
            }
            long dt = System.nanoTime() - t0;
            if (r >= warm) times[r - warm] = dt;
        }
        java.util.Arrays.sort(times);
        double med = (times[(runs - 1) / 2] + times[runs / 2]) / 2e6;
        System.out.printf("bytes=%d events=%d errors=%d median_ms=%.1f min_ms=%.1f max_ms=%.1f%n", data.length, events, errors, med, times[0] / 1e6, times[runs - 1] / 1e6);
    }
}
