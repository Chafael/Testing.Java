import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.chrome.ChromeOptions;
import java.util.HashMap;
import java.util.Map;

// Imports para generar nuestro log
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Main {

    // Función estática para que funcione dentro del main y guarde todo en un bloc de notas
    public static void registrarLog(String mensaje) {
        System.out.println(mensaje);
        String fechaHora = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        try (FileWriter fw = new FileWriter("log_ejecucion_main.txt", true);
             PrintWriter pw = new PrintWriter(fw)) {
            pw.println("[" + fechaHora + "] " + mensaje);
        } catch (IOException e) {
            System.out.println("Chin, no se pudo guardar el log: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        String[] usuarios = {
                "standard_user", "locked_out_user", "problem_user",
                "performance_glitch_user", "error_user", "visual_user"
        };

        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));

        registrarLog("Iniciando las pruebas de SauceDemo...\n");

        for (String usuario : usuarios) {
            registrarLog("=========================================");
            registrarLog("Probando con el usuario: " + usuario);

            try {
                driver.get("https://www.saucedemo.com/");

                driver.findElement(By.id("user-name")).clear();
                driver.findElement(By.id("user-name")).sendKeys(usuario);
                driver.findElement(By.id("password")).clear();
                driver.findElement(By.id("password")).sendKeys("secret_sauce");
                driver.findElement(By.id("login-button")).click();

                List<WebElement> errorMsg = driver.findElements(By.cssSelector("h3[data-test='error']"));
                if (!errorMsg.isEmpty()) {
                    registrarLog("No entró. Motivo: " + errorMsg.get(0).getText());
                    continue; // Brincamos al siguiente usuario porque este no pasó del login
                }

                List<WebElement> botones = driver.findElements(By.xpath("//button[text()='Add to cart']"));
                int agregados = 0;

                // Metemos 4 artículos
                for (int i = 0; i < 4; i++) {
                    botones.get(i).click();
                    agregados++;
                }

                String numeroCarrito = driver.findElement(By.className("shopping_cart_badge")).getText();
                registrarLog("Se le dio clic a " + agregados + " artículos.");
                registrarLog("El carrito dice que tiene: " + numeroCarrito + " artículos.");

                if (numeroCarrito.equals("4")) {
                    registrarLog("¡Prueba pasada con éxito!");
                } else {
                    registrarLog("Mmm, el carrito no registró los 4 artículos.");
                }

                driver.findElement(By.id("react-burger-menu-btn")).click();
                Thread.sleep(1000); // Pausita para que abra el menú lateral
                driver.findElement(By.id("logout_sidebar_link")).click();

            } catch (Exception e) {
                registrarLog("Tronó algo con este usuario. Seguro la página bloqueó los botones.");
            }
        }

        registrarLog("=========================================");
        registrarLog("Se acabaron las pruebas de Java.");
        driver.quit();
    }
}