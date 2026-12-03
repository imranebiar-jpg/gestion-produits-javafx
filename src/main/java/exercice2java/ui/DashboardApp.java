package exercice2java.ui;

import exercice2java.dao.ProduitDAO;
import exercice2java.model.Produit;
import exercice2java.service.ProduitFileService;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DashboardApp extends Application {

    private final ProduitDAO produitDAO = new ProduitDAO();
    private final ProduitFileService fileService = new ProduitFileService();
    private final ObservableList<Produit> produitsData = FXCollections.observableArrayList();

    private Label lblTotalProduits;
    private Label lblValeurStock;
    private Label lblFichiersInput;
    private Label lblFichiersOutputError;
    private Label lblStatus;
    private PieChart pieChart;

    @Override
    public void start(Stage stage) {
        // Barre du haut : titre + boutons
        Label titre = new Label("Dashboard - Gestion des Produits");
        titre.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Button btnTraiter = new Button("Traiter dossier input");
        btnTraiter.setStyle("-fx-background-color: #2e7d32; -fx-text-fill: white; -fx-font-weight: bold;");
        btnTraiter.setOnAction(e -> traiterFichiers());

        Button btnActualiser = new Button("Actualiser");
        btnActualiser.setOnAction(e -> chargerDonnees());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(10, titre, spacer, btnTraiter, btnActualiser);
        header.setAlignment(Pos.CENTER_LEFT);

        // Cartes de statistiques
        lblTotalProduits = new Label("0");
        lblValeurStock = new Label("0.00");
        lblFichiersInput = new Label("0");
        lblFichiersOutputError = new Label("0 / 0");

        HBox statsBox = new HBox(15,
                creerCarte("Produits en BD", lblTotalProduits),
                creerCarte("Valeur totale du stock", lblValeurStock),
                creerCarte("Fichiers dans input", lblFichiersInput),
                creerCarte("Output / Error", lblFichiersOutputError)
        );

        // Tableau des produits
        TableView<Produit> table = creerTableau();
        table.setItems(produitsData);
        HBox.setHgrow(table, Priority.ALWAYS);

        // Graphique par catégorie
        pieChart = new PieChart();
        pieChart.setTitle("Produits par catégorie");
        pieChart.setPrefWidth(320);

        HBox contenuPrincipal = new HBox(15, table, pieChart);
        VBox.setVgrow(contenuPrincipal, Priority.ALWAYS);

        // Barre de statut
        lblStatus = new Label("Prêt.");
        lblStatus.setStyle("-fx-text-fill: #555555;");

        VBox root = new VBox(15, header, statsBox, contenuPrincipal, lblStatus);
        root.setPadding(new Insets(15));

        chargerDonnees();

        Scene scene = new Scene(root, 950, 560);
        stage.setTitle("Exercice 2 - Dashboard Produits");
        stage.setScene(scene);
        stage.show();
    }

    private VBox creerCarte(String titre, Label valeurLabel) {
        Label lblTitre = new Label(titre);
        lblTitre.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666;");
        valeurLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        VBox carte = new VBox(5, lblTitre, valeurLabel);
        carte.setPadding(new Insets(10, 15, 10, 15));
        carte.setStyle("-fx-background-color: #f4f4f4; -fx-border-color: #cccccc; -fx-border-radius: 5; -fx-background-radius: 5;");
        HBox.setHgrow(carte, Priority.ALWAYS);
        return carte;
    }

    private TableView<Produit> creerTableau() {
        TableView<Produit> table = new TableView<>();

        TableColumn<Produit, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(60);

        TableColumn<Produit, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colNom.setPrefWidth(180);

        TableColumn<Produit, String> colCategorie = new TableColumn<>("Catégorie");
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colCategorie.setPrefWidth(140);

        TableColumn<Produit, Double> colPrix = new TableColumn<>("Prix");
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));
        colPrix.setPrefWidth(90);

        TableColumn<Produit, Integer> colQuantite = new TableColumn<>("Quantité");
        colQuantite.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colQuantite.setPrefWidth(90);

        table.getColumns().addAll(List.of(colId, colNom, colCategorie, colPrix, colQuantite));
        return table;
    }

    private void traiterFichiers() {
        String resultat = fileService.traiterDossierInput();
        lblStatus.setText(resultat);
        chargerDonnees();
        // Remettre le message du traitement si la BDD a réussi
        if (!lblStatus.getText().startsWith("Erreur BDD")) {
            lblStatus.setText(resultat);
        }
    }

    private void chargerDonnees() {
        int nbInput = fileService.compterFichiers(fileService.getInputDir());
        int nbOutput = fileService.compterFichiers(fileService.getOutputDir());
        int nbError = fileService.compterFichiers(fileService.getErrorDir());
        lblFichiersInput.setText(String.valueOf(nbInput));
        lblFichiersOutputError.setText(nbOutput + " / " + nbError);

        try {
            List<Produit> produits = produitDAO.findAll();
            produitsData.setAll(produits);

            lblTotalProduits.setText(String.valueOf(produits.size()));

            double valeurTotale = 0;
            Map<String, Integer> parCategorie = new HashMap<>();
            for (Produit p : produits) {
                valeurTotale += p.getPrix() * p.getQuantite();
                parCategorie.put(
                        p.getCategorie(),
                        parCategorie.getOrDefault(p.getCategorie(), 0) + 1
                );
            }
            lblValeurStock.setText(String.format("%.2f", valeurTotale));

            ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();
            for (Map.Entry<String, Integer> entry : parCategorie.entrySet()) {
                chartData.add(new PieChart.Data(entry.getKey() + " (" + entry.getValue() + ")", entry.getValue()));
            }
            pieChart.setData(chartData);

            lblStatus.setText("Données chargées (" + produits.size() + " produits).");
        } catch (SQLException e) {
            lblStatus.setText("Erreur BDD : vérifiez que MySQL (XAMPP) est démarré (" + e.getMessage() + ")");
        }
    }
}
