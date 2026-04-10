package ual.dwsc.test;

import static org.junit.Assert.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import ual.dwsc.core.Interest;
import ual.dwsc.core.News;
import ual.dwsc.xmlib.XMLCoder;
import ual.dwsc.xmlib.XMLDecoder;

public class XMLCoderDecoderTest {

	private List<News> newsList;
	private String tempPath;

	// Esta regla crea una carpeta temporal que se borra sola al terminar el test
	@Rule
	public TemporaryFolder tempFolder = new TemporaryFolder();

	@Before
	public void setUp() throws Exception {
		newsList = new ArrayList<>();
		News n1 = new News("23/03/2026", "Titulo de prueba", "Descripcion de prueba larga", Interest.alto,
				Arrays.asList("#UAL", "#Informatica"));
		newsList.add(n1);

		// Creamos un archivo temporal para las pruebas del Coder
		File tempFile = tempFolder.newFile("noticias_test.xml");
		tempPath = tempFile.getAbsolutePath();
	}

	// --- TESTS PARA XMLCoder ---

	@Test
	public void testCoder_Success() throws Exception {
		String result = XMLCoder.codeXML(newsList, tempPath);

		assertNotNull(result);
		assertTrue(result.contains("<titulo>Titulo de prueba</titulo>"));
		assertTrue(result.contains("<etiqueta>#UAL</etiqueta>"));

		// Verificar que el archivo físico se creó
		File f = new File(tempPath);
		assertTrue("El archivo XML debería existir", f.exists());
	}

	@Test
	public void testCoder_EmptyList() throws Exception {
		List<News> emptyList = new ArrayList<>();
		String result = XMLCoder.codeXML(emptyList, tempPath);
		assertEquals("ERROR empty list", result);
	}

	@Test(expected = Exception.class)
	public void testCoder_InvalidPath() throws Exception {
		// Intentar escribir en una ruta imposible
		XMLCoder.codeXML(newsList, "/ruta/que/no/existe/imposible.xml");
	}

	// --- TESTS PARA XMLDecoder ---

	@Test
	public void testDecoder_Success() {
		String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" + "<noticias><noticia>"
				+ "<fecha>23/03/2026</fecha><titulo>Test</titulo>"
				+ "<descripcion>Descripcion larga de prueba</descripcion>" + "<interes>medio</interes>"
				+ "<etiquetas><etiqueta>#Tag</etiqueta></etiquetas>" + "</noticia></noticias>";

		List<News> result = XMLDecoder.decodeXML(xml);

		assertEquals(1, result.size());
		assertEquals("Test", result.get(0).getTitulo());
		assertEquals(Interest.medio, result.get(0).getInteres());
	}

	@Test
	public void testDecoder_MalformedXML() {
		// XML sin cerrar tags
		String malformed = "<noticias><noticia><titulo>Error";
		List<News> result = XMLDecoder.decodeXML(malformed);

		assertTrue("Debe devolver una lista vacía si falla", result.isEmpty());
	}

	@Test
	public void testDecoder_MissingElements() {
		// Falta el elemento <fecha>, que es requerido por el if del Decoder
		String missingElement = "<noticias><noticia>" + "<titulo>Test</titulo><descripcion>Desc</descripcion>"
				+ "<interes>bajo</interes><etiquetas></etiquetas>" + "</noticia></noticias>";

		List<News> result = XMLDecoder.decodeXML(missingElement);
		assertTrue("Debe fallar si faltan nodos requeridos", result.isEmpty());
	}

	@Test
	public void testDecoder_InvalidInterest() {
		// Interés que no existe en el enum
		String badInterest = "<noticias><noticia>"
				+ "<fecha>01/01/2024</fecha><titulo>T</titulo><descripcion>D</descripcion>"
				+ "<interes>super-alto</interes><etiquetas></etiquetas>" + "</noticia></noticias>";

		List<News> result = XMLDecoder.decodeXML(badInterest);
		assertTrue(result.isEmpty());
	}

	@Test
	public void testDecoder_NodeTypeCoverage() {
		// XML con un comentario dentro de <noticias>
		// El comentario es un Node, pero NO es un ELEMENT_NODE
		// Esto obliga al 'if (newsNode.getNodeType() == Node.ELEMENT_NODE)' a evaluar
		// false
		String xmlWithComment = "<?xml version='1.0' encoding='UTF-8'?>" + "<noticias>" + "<noticia>"
				+ "<fecha>23/03/2026</fecha><titulo>Test</titulo>"
				+ "<descripcion>Descripcion larga de prueba</descripcion>"
				+ "<interes>medio</interes><etiquetas></etiquetas>" + "</noticia></noticias>";

		List<News> result = XMLDecoder.decodeXML(xmlWithComment);
		assertFalse(result.isEmpty());
	}

	@Test
	public void testDecoder_MissingFieldsBranches() {
		// 1. Probar que falta TITULO (lanza Exception "titulo es un campo requerido")
		String noTitle = "<noticias><noticia><fecha>23/03/2026</fecha>"
				+ "<descripcion>Desc</descripcion><interes>bajo</interes>"
				+ "<etiquetas></etiquetas></noticia></noticias>";
		assertTrue(XMLDecoder.decodeXML(noTitle).isEmpty());

		// 2. Probar que falta DESCRIPCION (lanza Exception "descripcion es un campo
		// requerido")
		String noDesc = "<noticias><noticia><fecha>23/03/2026</fecha>"
				+ "<titulo>Titulo</titulo><interes>bajo</interes>" + "<etiquetas></etiquetas></noticia></noticias>";
		assertTrue(XMLDecoder.decodeXML(noDesc).isEmpty());

		// 3. Probar que falta INTERES (lanza Exception "interes es un campo requerido")
		String noInterest = "<noticias><noticia><fecha>23/03/2026</fecha>"
				+ "<titulo>Titulo</titulo><descripcion>Descripcion larga</descripcion>"
				+ "<etiquetas></etiquetas></noticia></noticias>";
		assertTrue(XMLDecoder.decodeXML(noInterest).isEmpty());

		// 4. Probar que falta ETIQUETAS (lanza Exception "etiquetas es un campo
		// requerido")
		String noLabels = "<noticias><noticia><fecha>23/03/2026</fecha>"
				+ "<titulo>Titulo</titulo><descripcion>Descripcion larga</descripcion>"
				+ "<interes>bajo</interes></noticia></noticias>";
		assertTrue(XMLDecoder.decodeXML(noLabels).isEmpty());
	}

	// --- TEST DE INTEGRACIÓN (CODER + DECODER) ---

	@Test
	public void testIntegracion_CoderToDecoder() throws Exception {
		// 1. Codificar
		String xmlGenerated = XMLCoder.codeXML(newsList, tempPath);

		// 2. Decodificar lo generado
		List<News> decodedList = XMLDecoder.decodeXML(xmlGenerated);

		// 3. Comparar resultados
		assertEquals(newsList.size(), decodedList.size());
		assertEquals(newsList.get(0).getTitulo(), decodedList.get(0).getTitulo());
		assertEquals(newsList.get(0).getInteres(), decodedList.get(0).getInteres());
		assertEquals(newsList.get(0).getEtiquetas().get(0), decodedList.get(0).getEtiquetas().get(0));
	}
}