import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.time.LocalDate;

public class WeatherGUI {

    static JLabel tempLabel, conditionLabel, iconLabel, dateLabel;
    static JPanel forecastPanel;

    public static void main(String[] args) {

        JFrame frame = new JFrame("Weather App");
        frame.setSize(450, 550);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());


        JPanel top = new JPanel();
        JTextField cityField = new JTextField(15);
        JButton btn = new JButton("Search");

        btn.setBackground(new Color(0, 120, 215));
        btn.setForeground(Color.WHITE);

        top.add(cityField);
        top.add(btn);


        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        dateLabel = new JLabel(getDay(LocalDate.now()), JLabel.CENTER);
        dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        dateLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        iconLabel = new JLabel();
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        tempLabel = new JLabel("-- °C");
        tempLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        tempLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        conditionLabel = new JLabel("--");
        conditionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(Box.createVerticalStrut(10));
        card.add(dateLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(iconLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(tempLabel);
        card.add(conditionLabel);


        forecastPanel = new JPanel();
        forecastPanel.setLayout(new FlowLayout());

        JScrollPane scroll = new JScrollPane(forecastPanel);
        scroll.setPreferredSize(new Dimension(450, 180));

        frame.add(top, BorderLayout.NORTH);
        frame.add(card, BorderLayout.CENTER);
        frame.add(scroll, BorderLayout.SOUTH);

        btn.addActionListener(e -> {
            String city = cityField.getText().trim();
            if (!city.isEmpty()) {
                getWeather(city);
            }
        });

        frame.setVisible(true);
    }


    static String getDay(LocalDate date) {
        String name = date.getDayOfWeek().toString();
        return name.substring(0,1) + name.substring(1,3).toLowerCase();
    }

    static void getWeather(String city) {
        try {
            String apiKey = "5bab3b9fb85e77c540977b904af6836f";

            String encodedCity = URLEncoder.encode(city, "UTF-8");


            String url1 = "https://api.openweathermap.org/data/2.5/weather?q="
                    + encodedCity + "&appid=" + apiKey + "&units=metric";

            String result1 = getResponse(url1);


            if (result1.contains("\"cod\":\"404\"")) {
                JOptionPane.showMessageDialog(null, "City not found!");
                return;
            }

            String temp = extract(result1, "\"temp\":", ",");
            String condition = extract(result1, "\"main\":\"", "\"");
            String icon = extract(result1, "\"icon\":\"", "\"");

            tempLabel.setText(temp + " °C");
            conditionLabel.setText(condition);

            iconLabel.setIcon(new ImageIcon(
                    URI.create("http://openweathermap.org/img/wn/" + icon + "@2x.png").toURL()
            ));


            String url2 = "https://api.openweathermap.org/data/2.5/forecast?q="
                    + encodedCity + "&appid=" + apiKey + "&units=metric";

            String result2 = getResponse(url2);

            forecastPanel.removeAll();

            int index = 0;
            int count = 0;

            while (count < 5) {

                int dtIndex = result2.indexOf("\"dt_txt\":\"", index);
                if (dtIndex == -1) break;

                int start = dtIndex + 10;
                int end = result2.indexOf("\"", start);

                String dt = result2.substring(start, end);
                index = end;


                if (dt.contains("12:00:00")) {

                    String datePart = dt.split(" ")[0];

                    String day = "--";
                    try {
                        LocalDate d = LocalDate.parse(datePart);
                        day = getDay(d);
                    } catch (Exception e) {
                        day = "--";
                    }

                    int tempIndex = result2.indexOf("\"temp\":", dtIndex);
                    String tempVal = extract(result2.substring(tempIndex), "\"temp\":", ",");

                    int iconIndex = result2.indexOf("\"icon\":\"", dtIndex);
                    String iconVal = extract(result2.substring(iconIndex), "\"icon\":\"", "\"");

                    JPanel cardF = new JPanel();
                    cardF.setPreferredSize(new Dimension(90, 120));
                    cardF.setLayout(new BoxLayout(cardF, BoxLayout.Y_AXIS));

                    JLabel dLabel = new JLabel(day);
                    dLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

                    JLabel iconL = new JLabel();
                    iconL.setAlignmentX(Component.CENTER_ALIGNMENT);
                    iconL.setIcon(new ImageIcon(
                            URI.create("http://openweathermap.org/img/wn/" + iconVal + ".png").toURL()
                    ));

                    JLabel tempL = new JLabel(tempVal + "°C");
                    tempL.setAlignmentX(Component.CENTER_ALIGNMENT);

                    cardF.add(dLabel);
                    cardF.add(iconL);
                    cardF.add(tempL);

                    forecastPanel.add(cardF);

                    count++;
                }
            }

            forecastPanel.revalidate();
            forecastPanel.repaint();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }

    static String getResponse(String urlStr) throws Exception {
        URL url = URI.create(urlStr).toURL();

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(url.openStream())
        );

        StringBuilder res = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            res.append(line);
        }

        reader.close();
        return res.toString();
    }

    static String extract(String data, String key, String end) {
        int start = data.indexOf(key);
        if (start == -1) return "--";
        start += key.length();
        int endIndex = data.indexOf(end, start);
        return data.substring(start, endIndex);
    }
}