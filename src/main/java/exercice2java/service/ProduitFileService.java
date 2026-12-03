package exercice2java.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import exercice2java.dao.ProduitDAO;
import exercice2java.exception.MalformedFileException;
import exercice2java.model.Produit;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class ProduitFileService {

    private final Path inputDir;
    private final Path outputDir;
    private final Path errorDir;
    private final ProduitDAO produitDAO;
    private final ObjectMapper objectMapper;

    public ProduitFileService() {
        this(new ProduitDAO(), Paths.get("input"), Paths.get("output"), Paths.get("Error"));
    }

    public ProduitFileService(ProduitDAO produitDAO, Path inputDir, Path outputDir, Path errorDir) {
        this.produitDAO = produitDAO;
        this.inputDir = inputDir;
        this.outputDir = outputDir;
        this.errorDir = errorDir;
        this.objectMapper = new ObjectMapper();
        creerDossiers();
    }

    private void creerDossiers() {
        try {
            Files.createDirectories(inputDir);
            Files.createDirectories(outputDir);
            Files.createDirectories(errorDir);
        } catch (IOException e) {
            throw new RuntimeException("Impossible de créer les dossiers input/output/Error", e);
        }
    }

    /**
     * Parcourt le dossier input, cherche les fichiers .json et les traite.
     * Retourne un résumé du traitement.
     */
    public String traiterDossierInput() {
        creerDossiers();
        List<Path> fichiersJson = new ArrayList<>();

        try (Stream<Path> stream = Files.list(inputDir)) {
            stream.filter(Files::isRegularFile)
                  .filter(p -> p.getFileName().toString().toLowerCase().endsWith(".json"))
                  .forEach(fichiersJson::add);
        } catch (IOException e) {
            return "Erreur lors de la lecture du dossier input : " + e.getMessage();
        }

        if (fichiersJson.isEmpty()) {
            return "Aucun fichier JSON trouvé dans le dossier input.";
        }

        int succes = 0;
        int erreurs = 0;
        String derniereErreur = "";

        for (Path fichier : fichiersJson) {
            try {
                List<Produit> produits = lireEtParserJson(fichier);
                produitDAO.saveAll(produits);
                deplacerFichier(fichier, outputDir);
                succes++;
            } catch (MalformedFileException e) {
                erreurs++;
                derniereErreur = e.getMessage();
                deplacerFichier(fichier, errorDir);
            } catch (Exception e) {
                erreurs++;
                derniereErreur = e.getMessage();
                deplacerFichier(fichier, errorDir);
            }
        }

        String message = succes + " fichier(s) traité(s) -> output, " + erreurs + " erreur(s) -> Error.";
        if (!derniereErreur.isEmpty()) {
            message += " (" + derniereErreur + ")";
        }
        return message;
    }

    /**
     * Lit un fichier JSON et le parse en List<Produit>.
     * Lève MalformedFileException (non contrôlée) si le fichier est invalide.
     */
    public List<Produit> lireEtParserJson(Path fichier) {
        String contenu;
        try {
            contenu = Files.readString(fichier);
        } catch (IOException e) {
            throw new MalformedFileException("Impossible de lire le fichier : " + fichier.getFileName(), e);
        }

        if (contenu == null || contenu.trim().isEmpty()) {
            throw new MalformedFileException("Fichier JSON vide : " + fichier.getFileName());
        }

        List<Produit> produits;
        try {
            produits = objectMapper.readValue(contenu, new TypeReference<List<Produit>>() {});
        } catch (JsonProcessingException e) {
            throw new MalformedFileException("Format JSON invalide dans : " + fichier.getFileName(), e);
        }

        if (produits == null || produits.isEmpty()) {
            throw new MalformedFileException("La liste de produits est vide dans : " + fichier.getFileName());
        }

        for (Produit p : produits) {
            if (p.getNom() == null || p.getNom().trim().isEmpty()) {
                throw new MalformedFileException("Produit sans nom dans : " + fichier.getFileName());
            }
            if (p.getCategorie() == null || p.getCategorie().trim().isEmpty()) {
                throw new MalformedFileException("Produit sans catégorie dans : " + fichier.getFileName());
            }
            if (p.getPrix() < 0 || p.getQuantite() < 0) {
                throw new MalformedFileException("Prix ou quantité négatif(ve) pour : " + p.getNom());
            }
        }

        return produits;
    }

    private void deplacerFichier(Path source, Path destinationDir) {
        try {
            Path cible = destinationDir.resolve(source.getFileName());
            Files.move(source, cible, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("Erreur déplacement fichier " + source + " : " + e.getMessage());
        }
    }

    public int compterFichiers(Path dossier) {
        if (!Files.exists(dossier)) {
            return 0;
        }
        try (Stream<Path> stream = Files.list(dossier)) {
            return (int) stream.filter(Files::isRegularFile).count();
        } catch (IOException e) {
            return 0;
        }
    }

    public Path getInputDir() {
        return inputDir;
    }

    public Path getOutputDir() {
        return outputDir;
    }

    public Path getErrorDir() {
        return errorDir;
    }
}
