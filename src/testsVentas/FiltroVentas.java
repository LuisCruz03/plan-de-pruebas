package testsVentas;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class FiltroVentas {
	WebDriver driver;
	 WebDriverWait wait;
	 final String BASE = "https://belleza-femenina-system-admin-production.up.railway.app";
	 
	@BeforeClass
	public void setUp() {
	    driver = new ChromeDriver();
	    driver.manage().window().maximize();
	    wait = new WebDriverWait(driver, Duration.ofSeconds(15));
	}
	
	@AfterClass
   public void tearDown() {
       // driver.quit(); // 🔸 Comentar si querés mantener el navegador abierto
       
   }
	
	@Test(priority = 0)
   public void validar() {
       driver.get(BASE);

       WebElement usuario = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("usuario")));
       usuario.clear();
       usuario.sendKeys("luis");

       WebElement contrasenia = driver.findElement(By.name("contrasenia"));
       contrasenia.clear();
       contrasenia.sendKeys("#Prueba123");

       WebElement btnLogin = driver.findElement(By.cssSelector("button.btnFeminine, button[class*='btnFeminine']"));
       btnLogin.click();

       wait.until(ExpectedConditions.or(
               ExpectedConditions.urlContains("/inicio"),
               ExpectedConditions.urlContains("/panel"),
               ExpectedConditions.urlContains("/dashboard")
       ));

       System.out.println("Sesión iniciada correctamente");

       driver.get(BASE + "/ventas");

       System.out.println("Página de Ventas cargada correctamente");
       
       String fechaInicio = "04-11-2025";
       String fechaFin = "04-11-2025";

       driver.findElement(By.id("fecha_inicio")).sendKeys(Keys.chord(Keys.CONTROL, "a"), fechaInicio);
       driver.findElement(By.id("fecha_fin")).sendKeys(Keys.chord(Keys.CONTROL, "a"), fechaFin);

       // 🧭 Clic en Filtrar
       driver.findElement(By.xpath("//button[contains(text(),'Filtrar')]")).click();

       // 🕐 Esperar que se actualice la tabla
       wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("table.table")));

       // 🧾 Obtener las fechas de la tabla
       List<WebElement> fechas = driver.findElements(By.xpath("//table//tbody//tr/td[4]"));

       DateTimeFormatter formatoEntrada = DateTimeFormatter.ofPattern("dd-MM-yyyy");
       LocalDate inicio = LocalDate.parse(fechaInicio, formatoEntrada);
       LocalDate fin = LocalDate.parse(fechaFin, formatoEntrada);

       boolean todasEnRango = true;
       for (WebElement f : fechas) {
           String textoFecha = f.getText().trim();
           if (textoFecha.isEmpty()) continue;

           // 🔹 Cortar hora si viene con hora (ej: "2025-11-03 15:18:38")
           String soloFecha = textoFecha.split(" ")[0];

           // 🔹 El formato real que muestra Laravel (yyyy-MM-dd)
           DateTimeFormatter formatoTabla = DateTimeFormatter.ofPattern("yyyy-MM-dd");
           LocalDate fecha = LocalDate.parse(soloFecha, formatoTabla);

           if (fecha.isBefore(inicio) || fecha.isAfter(fin)) {
               todasEnRango = false;
               System.out.println("Fecha fuera de rango: " + fecha);
           }
       }

       // ✅ Validaciones finales
       Assert.assertTrue(fechas.size() > 0, "No se encontraron ventas en el rango de fechas.");
       Assert.assertTrue(todasEnRango, "Existen ventas fuera del rango de fechas.");

       System.out.println("Filtro de ventas entre " + fechaInicio + " y " + fechaFin + " verificado correctamente.");
   }
	
}
