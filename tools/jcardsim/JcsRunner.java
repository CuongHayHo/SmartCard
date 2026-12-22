import com.licel.jcardsim.base.Simulator;
import com.licel.jcardsim.utils.AIDUtil;
import com.licel.jcardsim.utils.ByteUtil;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import javacard.framework.Applet;

/**
 * Cầu nối giữa run_tests.py và jCardSim. Mỗi dòng vào là một lệnh:
 * INSTALL aid lớp tham_số, SEND apdu, RESET. Mỗi lệnh trả về một dòng hex.
 */
public class JcsRunner {

    public static void main(String[] args) throws Exception {
        // jCardSim in nhật ký ra System.out, tách riêng để không lẫn vào phản hồi
        PrintStream out = System.out;
        System.setOut(System.err);
        Simulator sim = new Simulator();
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        for (String line; (line = in.readLine()) != null; ) {
            String[] w = line.trim().split(" ");
            String reply = "9000";
            try {
                if (w[0].equals("INSTALL")) {
                    byte[] params = ByteUtil.byteArray(w[3]);
                    Class<? extends Applet> c = Class.forName(w[2]).asSubclass(Applet.class);
                    sim.installApplet(AIDUtil.create(w[1]), c, params, (short) 0, (byte) params.length);
                } else if (w[0].equals("SEND")) {
                    reply = ByteUtil.hexString(sim.transmitCommand(ByteUtil.byteArray(w[1])));
                } else {
                    sim.reset();
                }
            } catch (Throwable e) {
                System.err.println(e);
                reply = "6444";
            }
            out.println(reply);
            out.flush();
        }
    }
}
