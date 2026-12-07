package jupiter;

/**
 *
 * @author Taif Alzahrani
 */
public class Jupiter {

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new JupiterMain().setVisible(true);
            }
        });
    }

}
