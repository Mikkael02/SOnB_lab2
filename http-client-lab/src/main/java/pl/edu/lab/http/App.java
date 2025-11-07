package pl.edu.lab.http;

public class App {
    public static void main(String[] args) {
        try {
            PolishApisClient api = new PolishApisClient();

            // Interpelacje do "minister zdrowia", kadencja 9, weź 5 sztuk od offsetu 10
            api.getInterpellations(9, "minister zdrowia", 10, 5);

            // Ostatnio zmienione druki z kadencji 10
            api.getLatestPrints(10, 3);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
