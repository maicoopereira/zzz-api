package com.maico.zzz_api.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

@RestController
public class DbAdminController {

    @Autowired
    private DataSource dataSource;

    @GetMapping(value = "/banco", produces = "text/html")
    public String verBanco() {
        StringBuilder html = new StringBuilder("<html><body style='font-family: Arial; padding: 20px; background-color: #1e1e1e; color: #fff;'><h2>Visualizador do Banco de Dados ZZZ</h2>");
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
             
            html.append("<h3>Tabela 'AGENTES' (Ellen Joe)</h3>");
            html.append("<table border='1' cellpadding='8' style='border-collapse: collapse; width: 100%; border: 1px solid #555; text-align: left;'>");
            html.append("<tr style='background-color: #333;'><th>ID</th><th>NOME</th><th>ELEMENTO</th><th>MOTOR-W ID</th><th>HABILIDADE PRINCIPAL</th><th>DISCOS EQUIPADOS (IDs)</th></tr>");
            
            ResultSet rsData = stmt.executeQuery("SELECT * FROM agentes");
            while(rsData.next()) {
                html.append("<tr>")
                    .append("<td>").append(rsData.getString("id")).append("</td>")
                    .append("<td>").append(rsData.getString("nome")).append("</td>")
                    .append("<td>").append(rsData.getString("elemento")).append("</td>")
                    .append("<td>").append(rsData.getString("motor_w_id")).append("</td>")
                    .append("<td>").append(rsData.getString("habilidade_principal")).append("</td>")
                    .append("<td>[ ").append(rsData.getString("disco_1_id")).append(", ").append(rsData.getString("disco_2_id")).append(", ").append(rsData.getString("disco_3_id")).append(", ").append(rsData.getString("disco_4_id")).append(", ").append(rsData.getString("disco_5_id")).append(", ").append(rsData.getString("disco_6_id")).append(" ]</td>")
                    .append("</tr>");
            }
            html.append("</table>");

            html.append("<h3>Tabela 'DISCOS' (Sub-status e Upgrades)</h3>");
            html.append("<table border='1' cellpadding='8' style='border-collapse: collapse; width: 100%; border: 1px solid #555; text-align: left; font-size: 14px;'>");
            html.append("<tr style='background-color: #333;'><th>ID</th><th>CONJUNTO</th><th>POSIÇÃO</th><th>RANK/LVL</th><th>STATUS PRINCIPAL</th><th>SUB 1</th><th>SUB 2</th><th>SUB 3</th><th>SUB 4</th></tr>");
            
            ResultSet rsDiscos = stmt.executeQuery("SELECT * FROM discos ORDER BY posicao ASC");
            while(rsDiscos.next()) {
                html.append("<tr>")
                    .append("<td>").append(rsDiscos.getString("id")).append("</td>")
                    .append("<td>").append(rsDiscos.getString("nome_conjunto")).append("</td>")
                    .append("<td>").append(rsDiscos.getString("posicao")).append("</td>")
                    .append("<td>").append(rsDiscos.getString("rank_disco")).append(" / ").append(rsDiscos.getString("nivel")).append("</td>")
                    .append("<td>").append(rsDiscos.getString("tipo_status_principal")).append(" (").append(rsDiscos.getString("valor_status_principal")).append(")</td>")
                    
                    // Lógica para mostrar os substatus formatados
                    .append("<td>").append(formatSub(rsDiscos, 1)).append("</td>")
                    .append("<td>").append(formatSub(rsDiscos, 2)).append("</td>")
                    .append("<td>").append(formatSub(rsDiscos, 3)).append("</td>")
                    .append("<td>").append(formatSub(rsDiscos, 4)).append("</td>")
                    
                    .append("</tr>");
            }
            html.append("</table>");
            
        } catch (Exception e) {
            html.append("<p style='color: red;'>Erro: ").append(e.getMessage()).append("</p>");
        }
        html.append("</body></html>");
        return html.toString();
    }
    
    private String formatSub(ResultSet rs, int index) throws Exception {
        String tipo = rs.getString("sub" + index + "_tipo");
        if (tipo == null) return "-";
        String valor = rs.getString("sub" + index + "_valor");
        int upgrades = rs.getInt("sub" + index + "_upgrades");
        String upStr = upgrades > 0 ? " <b style='color:#0f0;'>(+" + upgrades + ")</b>" : "";
        return tipo + " " + valor + upStr;
    }
}
