package exercice2java;

import exercice2java.dao.ProduitDAO;
import exercice2java.exception.MalformedFileException;
import exercice2java.model.Produit;
import exercice2java.service.ProduitFileService;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AppTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    @Test
    public void malformedFileExceptionEstNonControlee() {
        MalformedFileException ex = new MalformedFileException("Erreur test");
        assertTrue(ex instanceof RuntimeException);
    }

    @Test
    public void fichierJsonValideEstParseEtDeplaceVersOutput() throws IOException {
        Path input = tempFolder.newFolder("input").toPath();
        Path output = tempFolder.newFolder("output").toPath();
        Path error = tempFolder.newFolder("Error").toPath();

        Path jsonFile = input.resolve("valide.json");
        Files.writeString(jsonFile, """
                [
                  {"nom": "Clavier", "categorie": "Info", "prix": 200.0, "quantite": 5}
                ]
                """);

        List<Produit> sauvegardes = new ArrayList<>();
        ProduitDAO fakeDao = new ProduitDAO() {
            @Override
            public void saveAll(List<Produit> produits) {
                sauvegardes.addAll(produits);
            }
        };

        ProduitFileService service = new ProduitFileService(fakeDao, input, output, error);
        service.traiterDossierInput();

        assertEquals(1, sauvegardes.size());
        assertEquals("Clavier", sauvegardes.get(0).getNom());
        assertFalse(Files.exists(jsonFile));
        assertTrue(Files.exists(output.resolve("valide.json")));
        assertFalse(Files.exists(error.resolve("valide.json")));
    }

    @Test
    public void fichierJsonMalFormeEstDeplaceVersError() throws IOException {
        Path input = tempFolder.newFolder("input").toPath();
        Path output = tempFolder.newFolder("output").toPath();
        Path error = tempFolder.newFolder("Error").toPath();

        Path badFile = input.resolve("invalide.json");
        Files.writeString(badFile, "{ json casse !!!");

        ProduitDAO fakeDao = new ProduitDAO() {
            @Override
            public void saveAll(List<Produit> produits) {
                fail("Ne doit pas appeler saveAll pour un fichier invalide");
            }
        };

        ProduitFileService service = new ProduitFileService(fakeDao, input, output, error);
        service.traiterDossierInput();

        assertFalse(Files.exists(badFile));
        assertFalse(Files.exists(output.resolve("invalide.json")));
        assertTrue(Files.exists(error.resolve("invalide.json")));
    }

    @Test(expected = MalformedFileException.class)
    public void prixNegatifLeveMalformedFileException() throws IOException {
        Path input = tempFolder.newFolder("input").toPath();
        Path output = tempFolder.newFolder("output").toPath();
        Path error = tempFolder.newFolder("Error").toPath();

        Path file = input.resolve("negatif.json");
        Files.writeString(file, """
                [
                  {"nom": "Souris", "categorie": "Info", "prix": -10.0, "quantite": 2}
                ]
                """);

        ProduitFileService service = new ProduitFileService(new ProduitDAO(), input, output, error);
        service.lireEtParserJson(file);
    }
}
