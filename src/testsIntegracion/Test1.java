package testsIntegracion;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

public class Test1 {

    WebDriver driver;
    WebDriverWait wait;
    final String BASE = "https://belleza-femenina-system-admin-production.up.railway.app";

    @BeforeClass
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    @AfterClass
    public void tearDown() {
        // driver.quit();
        System.out.println("✅ Navegador queda abierto para inspección manual.");
    }

    @Test(priority = 1)
    public void validarIntegracionVentasProductos() {
        // 1) Login admin
        driver.get(BASE);
        WebElement usuario = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("usuario")));
        usuario.clear(); usuario.sendKeys("luis");
        WebElement contrasenia = driver.findElement(By.name("contrasenia"));
        contrasenia.clear(); contrasenia.sendKeys("#Prueba123");
        driver.findElement(By.cssSelector("button.btnFeminine, button[class*='btnFeminine']")).click();
        wait.until(ExpectedConditions.or(
            ExpectedConditions.urlContains("/inicio"),
            ExpectedConditions.urlContains("/panel"),
            ExpectedConditions.urlContains("/dashboard")
        ));
        System.out.println("Sesión iniciada correctamente");

       
        driver.get(BASE + "/variantes-productos");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("table")));
        WebElement fila = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table/tbody/tr[1]")));

        String producto = textOf(fila, "./td[1]");
        String talla    = textOf(fila, "./td[2]");
        String color    = textOf(fila, "./td[3]");
        int stockInicial = parseEntero(textOf(fila, "./td[4]"));

        System.out.println("Variante elegida:");
        System.out.println("   Producto: " + producto);
        System.out.println("   Talla   : " + talla);
        System.out.println("   Color   : " + color);
        System.out.println("   Stock   : " + stockInicial);

       
        driver.get(BASE + "/ventas");

        WebElement btnNuevaVenta = wait.until(ExpectedConditions.elementToBeClickable(
            By.cssSelector("a.btn.btn-primary.btn-sm.float-right")
        ));
        btnNuevaVenta.click();
        System.out.println("Ingresando a 'Nueva Venta'");

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("formVenta")));

        
        WebElement clienteInput = driver.findElement(By.id("clienteInput"));
        clienteInput.clear();
        clienteInput.sendKeys("Luis");
        pause(800);
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("#clientesList a"))).click();

        
        Select productoSelect = new Select(driver.findElement(By.id("producto")));
        selectExactByVisibleText(productoSelect, producto);

        
        wait.until(driver1 -> {
            List<WebElement> opts = new Select(driver.findElement(By.id("variante"))).getOptions();
            return opts != null && opts.size() > 1; // asumiendo que la 0 es "Seleccione..."
        });

        
        Select varianteSelect = new Select(driver.findElement(By.id("variante")));
        boolean varianteSeleccionada = selectVarianteByTallaColor(varianteSelect, talla, color);

        if (!varianteSeleccionada) {
            
            System.out.println("❌ No se encontró variante con talla='" + talla + "' y color='" + color + "'. Opciones disponibles:");
            for (WebElement opt : varianteSelect.getOptions()) {
                System.out.println("   - " + opt.getText());
            }
            Assert.fail("No se pudo seleccionar la variante correcta (talla + color).");
        }

      
        WebElement cantidadInput = driver.findElement(By.id("cantidad"));
        cantidadInput.clear();
        cantidadInput.sendKeys("2");

      
        driver.findElement(By.id("agregar")).click();
        driver.findElement(By.cssSelector("button.btn-success")).click();

        pause(1500);
        boolean exito = driver.getPageSource().contains("Venta registrada exitosamente")
                     || driver.getPageSource().contains("Venta registrada correctamente");
        Assert.assertTrue(exito, "No se confirmó el registro de la venta.");
        System.out.println("Venta registrada correctamente.");

       
        driver.get(BASE + "/variantes-productos");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("table")));

        String xpathBusqueda = String.format(
            "//table/tbody/tr[td[contains(.,'%s')] and td[contains(.,'%s')] and td[contains(.,'%s')]]",
            escapeXPath(producto), escapeXPath(talla), escapeXPath(color)
        );

        WebElement filaProductoActualizado = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpathBusqueda)));
        int stockFinal = parseEntero(textOf(filaProductoActualizado, "./td[4]"));

        System.out.println("Stock después de la venta: " + stockFinal);

       
        int diferencia = stockInicial - stockFinal;
        Assert.assertEquals(diferencia, 2, "Stock incorrecto. Esperado -2, obtenido: " + diferencia);
        System.out.println("Integración validada: el stock se redujo exactamente en 2 unidades.");
    }

    // ============================
    // Helpers
    // ============================
    private static String textOf(WebElement base, String relativeXpath) {
        return base.findElement(By.xpath(relativeXpath)).getText().trim();
    }

    private static int parseEntero(String s) {
       
        return Integer.parseInt(s.replaceAll("[^0-9-]", ""));
    }

    /** Seleccionar option cuyo texto visible sea EXACTAMENTE igual (trim + case sensitive) */
    private static void selectExactByVisibleText(Select select, String exactText) {
        boolean found = false;
        for (WebElement opt : select.getOptions()) {
            if (opt.getText().trim().equals(exactText.trim())) {
                select.selectByVisibleText(opt.getText());
                found = true;
                break;
            }
        }
        if (!found) {
            System.out.println("Producto no encontrado exactamente en el combo. Opciones:");
            for (WebElement opt : select.getOptions()) System.out.println("   - " + opt.getText());
            throw new NoSuchElementException("No se encontró el producto exacto: " + exactText);
        }
    }

    
    private static boolean selectVarianteByTallaColor(Select varianteSelect, String talla, String color) {
        String t = normalize(talla);
        String c = normalize(color);

        for (WebElement opt : varianteSelect.getOptions()) {
            String txt = normalize(opt.getText());
            if (txt.contains(t) && txt.contains(c)) {
                varianteSelect.selectByVisibleText(opt.getText());
                System.out.println("✅ Variante seleccionada: " + opt.getText());
                return true;
            }
        }
        return false;
    }

    private static String normalize(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }

    /** Escapar comillas simples para usarlas en contains() de XPath. */
    private static String escapeXPath(String s) {
        if (s == null) return "";
        return s.replace("'", "\\'");
    }

    private void pause(int ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { /* ignore */ }
    }
}
