package org.openjfx.screen;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.openjfx.model.Hall;
import org.openjfx.model.Ticket;

import java.util.List;

/**
 * Диалог визуального выбора места в зале
 */
public class SeatSelectionDialog extends Dialog<SeatSelectionDialog.SeatSelection> {
    private final Hall hall;
    private final List<Ticket> occupiedTickets;
    private Button[][] seatButtons;
    private SeatSelection selectedSeat;

    public SeatSelectionDialog(Hall hall, List<Ticket> occupiedTickets) {
        this.hall = hall;
        this.occupiedTickets = occupiedTickets;

        setTitle("Выбор места");
        setHeaderText("Зал: " + hall.getName() + " (" + hall.getTotalSeats() + " мест)");

        ButtonType selectButtonType = new ButtonType("Выбрать", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(selectButtonType, ButtonType.CANCEL);

        GridPane seatsGrid = createSeatsGrid();

        VBox content = new VBox(16);
        content.setPadding(new Insets(20));

        // Легенда
        HBox legend = new HBox(16);
        legend.setAlignment(Pos.CENTER);
        legend.setPadding(new Insets(8, 16, 8, 16));
        legend.setStyle(
            "-fx-background-color: #25262b; -fx-background-radius: 8;" +
            "-fx-border-color: #373a40; -fx-border-width: 1; -fx-border-radius: 8;");

        legend.getChildren().addAll(
            createLegendItem("Свободно", "#4caf50"),
            createLegendItem("Занято", "#ef5350"),
            createLegendItem("Выбрано", "#5c6bc0")
        );

        // Экран
        Label screenLabel = new Label("ЭКРАН");
        screenLabel.setStyle(
            "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #909399;" +
            "-fx-padding: 8 32; -fx-background-color: #25262b; -fx-background-radius: 4;");
        screenLabel.setAlignment(Pos.CENTER);
        screenLabel.setMaxWidth(Double.MAX_VALUE);

        ScrollPane scrollPane = new ScrollPane(seatsGrid);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(400);
        scrollPane.setStyle("-fx-background-color: transparent;");

        content.getChildren().addAll(legend, screenLabel, scrollPane);

        getDialogPane().setContent(content);
        getDialogPane().setPrefWidth(600);

        setResultConverter(dialogButton -> {
            if (dialogButton == selectButtonType) {
                return selectedSeat;
            }
            return null;
        });
    }

    private HBox createLegendItem(String text, String color) {
        HBox item = new HBox(6);
        item.setAlignment(Pos.CENTER);

        Region colorBox = new Region();
        colorBox.setMinSize(14, 14);
        colorBox.setMaxSize(14, 14);
        colorBox.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 3;");

        Label label = new Label(text);
        label.setStyle("-fx-text-fill: #909399; -fx-font-size: 12px;");

        item.getChildren().addAll(colorBox, label);
        return item;
    }

    private GridPane createSeatsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(5);
        grid.setVgap(5);
        grid.setAlignment(Pos.CENTER);
        grid.setPadding(new Insets(10));

        seatButtons = new Button[hall.getRows()][hall.getSeatsPerRow()];

        for (int row = 0; row < hall.getRows(); row++) {
            Label rowLabel = new Label("Ряд " + (row + 1));
            rowLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #909399; -fx-font-size: 12px;");
            rowLabel.setMinWidth(50);
            grid.add(rowLabel, 0, row);

            for (int seat = 0; seat < hall.getSeatsPerRow(); seat++) {
                int finalRow = row + 1;
                int finalSeat = seat + 1;

                boolean isOccupied = isOccupied(finalRow, finalSeat);

                Button seatButton = new Button(String.valueOf(finalSeat));
                seatButton.setMinSize(40, 40);
                seatButton.setMaxSize(40, 40);

                if (isOccupied) {
                    seatButton.setStyle(
                        "-fx-background-color: #ef5350; -fx-text-fill: white;" +
                        "-fx-background-radius: 6; -fx-font-size: 11px;");
                    seatButton.setDisable(true);
                } else {
                    seatButton.setStyle(
                        "-fx-background-color: #4caf50; -fx-text-fill: white;" +
                        "-fx-background-radius: 6; -fx-font-size: 11px; -fx-cursor: hand;");
                    seatButton.setOnAction(e -> selectSeat(seatButton, finalRow, finalSeat));
                }

                seatButtons[row][seat] = seatButton;
                grid.add(seatButton, seat + 1, row);
            }
        }

        return grid;
    }

    private boolean isOccupied(int row, int seat) {
        return occupiedTickets.stream()
            .anyMatch(t -> t.getSeatRow() == row && t.getSeatNumber() == seat);
    }

    private void selectSeat(Button button, int row, int seat) {
        if (selectedSeat != null) {
            Button prevButton = seatButtons[selectedSeat.row - 1][selectedSeat.seat - 1];
            prevButton.setStyle(
                "-fx-background-color: #4caf50; -fx-text-fill: white;" +
                "-fx-background-radius: 6; -fx-font-size: 11px; -fx-cursor: hand;");
        }

        button.setStyle(
            "-fx-background-color: #5c6bc0; -fx-text-fill: white;" +
            "-fx-background-radius: 6; -fx-font-size: 11px; -fx-cursor: hand;");
        selectedSeat = new SeatSelection(row, seat);
    }

    public static class SeatSelection {
        public final int row;
        public final int seat;

        public SeatSelection(int row, int seat) {
            this.row = row;
            this.seat = seat;
        }
    }
}
