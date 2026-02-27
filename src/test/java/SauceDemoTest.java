import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Imports agregados para poder crear y escribir en el archivo de texto
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SauceDemoTest {

    WebDriver driver;

    // Función que imprime en consola y al mismo tiempo guarda en el bloc de notas
    private void registrarLog(String mensaje) {
        System.out.println(mensaje);
        String fechaHora = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        try (FileWriter fw = new FileWriter("log_ejecucion.txt", true);
             PrintWriter pw = new PrintWriter(fw)) {
            pw.println("[" + fechaHora + "] " + mensaje);
        } catch (IOException e) {
            System.out.println("No se pudo guardar el log: " + e.getMessage());
        }
    }

    @BeforeEach
    public void configurarNavegador() {
        ChromeOptions options = new ChromeOptions();
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        options.setExperimentalOption("prefs", prefs);
        options.addArguments("--disable-features=PasswordLeakDetection");

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    @Test
    public void probarUsuarios() {
        String[] usuarios = {
                "standard_user", "locked_out_user", "problem_user",
                "performance_glitch_user", "error_user", "visual_user"
        };

        registrarLog("Iniciando las pruebas con JUnit...\n");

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
                    continue;
                }

                List<WebElement> botones = driver.findElements(By.xpath("//button[text()='Add to cart']"));
                int agregados = 0;

                for (int i = 0; i < 4; i++) {
                    botones.get(i).click();
                    agregados++;
                }

                List<WebElement> iconoCarrito = driver.findElements(By.className("shopping_cart_badge"));
                if (!iconoCarrito.isEmpty()) {
                    String numeroCarrito = iconoCarrito.get(0).getText();
                    registrarLog("Se le dio clic a " + agregados + " artículos.");
                    registrarLog("El carrito dice que tiene: " + numeroCarrito + " artículos.");

                    if (numeroCarrito.equals("4")) {
                        registrarLog("¡Prueba pasada con éxito!");
                    } else {
                        registrarLog("Mmm, el carrito no registró los 4 artículos.");
                    }
                } else {
                    registrarLog("El carrito de plano ni se actualizó o está roto.");
                }

            } catch (Exception e) {
                registrarLog("Tronó algo con este usuario.");
            } finally {
                driver.manage().deleteAllCookies();
            }
        }
        registrarLog("=========================================");
    }

    @AfterEach
    public void apagarTodo() {
        registrarLog("Cerrando el navegador desde JUnit...");
        if (driver != null) {
            driver.quit();
        }
    }
}