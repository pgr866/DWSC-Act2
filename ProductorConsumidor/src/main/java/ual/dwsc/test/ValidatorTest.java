package ual.dwsc.test;

import static org.junit.Assert.*;
import java.io.File;
import org.junit.BeforeClass;
import org.junit.Test;
import ual.dwsc.xmlib.Validator;

public class ValidatorTest {

	// Ajusta estas rutas según la estructura de tu proyecto
	private static String xsdPath;
	private static String xmlPath;

	@BeforeClass
	public static void setup() {
		// Buscamos los archivos en la ruta típica de un proyecto Maven/Gradle Web
		xsdPath = "src/main/webapp/noticias.xsd";
		xmlPath = "src/main/webapp/noticias_valid.xml";
	}

	// --- TESTS DE VALIDACIÓN POR STRING ---

	@Test
	public void testValidateXMLFromString_Success() {
		String validXML = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" + "<noticias><noticia>"
				+ "<fecha>23/03/2026</fecha>" + "<titulo>Titulo Valido</titulo>"
				+ "<descripcion>Esta es una descripcion lo suficientemente larga para el XSD</descripcion>"
				+ "<interes>alto</interes>" + "<etiquetas><etiqueta>#Test</etiqueta></etiquetas>"
				+ "</noticia></noticias>";

		assertTrue("El XML debería ser válido", Validator.validateXMLFromString(validXML, xsdPath));
	}

	@Test
	public void testValidateXMLFromString_ValidationError() {
		// Título demasiado corto (el XSD pide {5,30})
		String invalidXML = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" + "<noticias><noticia>"
				+ "<fecha>23/03/2026</fecha>" + "<titulo>A</titulo>"
				+ "<descripcion>Descripción válida y larga para pasar el filtro del XSD</descripcion>"
				+ "<interes>alto</interes>" + "<etiquetas><etiqueta>#Test</etiqueta></etiquetas>"
				+ "</noticia></noticias>";

		assertFalse("Debería fallar por longitud de título", Validator.validateXMLFromString(invalidXML, xsdPath));
	}

	@Test
	public void testValidateXMLFromString_MalformedXML() {
		String malformedXML = "<noticias><noticia> Sin cerrar tags";
		assertFalse("Debería fallar por XML mal formado", Validator.validateXMLFromString(malformedXML, xsdPath));
	}

	// --- TESTS DE VALIDACIÓN POR ARCHIVO ---

	@Test
	public void testValidate_Success() {
		// Verifica si el archivo existe antes de testear (evita falsos negativos por
		// entorno)
		File f = new File(xmlPath);
		if (f.exists()) {
			assertTrue("El archivo XML físico debería ser válido", Validator.validate(xmlPath, xsdPath));
		}
	}

	@Test
	public void testValidate_FileNotFound() {
		assertFalse("Debería retornar false si el archivo no existe",
				Validator.validate("ruta/inexistente.xml", xsdPath));
	}

	// --- TESTS DE VALORES NULOS O VACÍOS (Cobertura de ramas if) ---

	@Test
	public void testNullInputs() {
		assertFalse(Validator.validate(null, xsdPath));
		assertFalse(Validator.validate(xmlPath, null));
		assertFalse(Validator.validate("", xsdPath));

		assertFalse(Validator.validateXMLFromString(null, xsdPath));
		assertFalse(Validator.validateXMLFromString("<xml/>", ""));
	}

	// --- TEST DE ERROR SEMÁNTICO (Enumerados) ---

	@Test
	public void testInvalidEnumeration() {
		// Interés "super-alto" no existe en el XSD
		String invalidEnumXML = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" + "<noticias><noticia>"
				+ "<fecha>23/03/2026</fecha>" + "<titulo>Titulo Valido</titulo>"
				+ "<descripcion>Descripcion de mas de veinte caracteres para validar</descripcion>"
				+ "<interes>super-alto</interes>" + "<etiquetas><etiqueta>#Java</etiqueta></etiquetas>"
				+ "</noticia></noticias>";

		assertFalse("Debería fallar porque 'super-alto' no está permitido",
				Validator.validateXMLFromString(invalidEnumXML, xsdPath));
	}

	@Test
	public void testValidatePathBranches() {
		// Probamos cada una de las 4 condiciones del IF de rutas de archivo
		assertFalse("xmlPath null", Validator.validate(null, xsdPath));
		assertFalse("xmlPath vacío", Validator.validate("", xsdPath));
		assertFalse("xsdPath null", Validator.validate(xmlPath, null));
		assertFalse("xsdPath vacío", Validator.validate(xmlPath, ""));
	}

	@Test
	public void testValidateStringBranches() {
		// Probamos cada una de las 4 condiciones del IF de validación por String
		assertFalse("xmlContent null", Validator.validateXMLFromString(null, xsdPath));
		assertFalse("xmlContent vacío", Validator.validateXMLFromString("", xsdPath));
		assertFalse("xsdPath null", Validator.validateXMLFromString("<xml/>", null));
		assertFalse("xsdPath vacío", Validator.validateXMLFromString("<xml/>", ""));
	}
}