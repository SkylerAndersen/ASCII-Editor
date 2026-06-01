public class Main {
    public static void main (String[] args) {
        boolean devModeEnabled = ( args.length > 0 && args[0].equals("--dev-mode") );
        Application application = new Application(devModeEnabled);
    }
}
