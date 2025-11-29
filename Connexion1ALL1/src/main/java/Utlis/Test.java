package Utlis;

import Entite.Personne;
import Services.ServicePersonne;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class Test {
    public static void main(String[] args) {
        // Vérifier singleton DataSource
        DataSource data1=DataSource.getInstance();
        DataSource data2=DataSource.getInstance();

        System.out.println("DataSource instances:");
        System.out.println(data1);
        System.out.println(data2);

        Connection con1=DataSource.getInstance().getCon();
        Connection con2=DataSource.getInstance().getCon();

        System.out.println("Connections:");
        System.out.println(con1);
        System.out.println(con2);

        ServicePersonne service = new ServicePersonne();
        try {
            Personne p = new Personne("Saberoo", "hamouda", 30);
            boolean added = service.ajouter(p);
            System.out.println("Ajouté: " + added + " -> id=" + p.getId());

            List<Personne> list = service.afficher();
            System.out.println("Liste après ajout:");
            list.forEach(System.out::println);

            Personne found = service.findById(p.getId());
            System.out.println("Trouvé par id: " + found);

            if (found != null) {
                found.setNom("Si Sassi");
                found.setAge(31);
                boolean updated = service.modifier(found);
                System.out.println("Mis à jour: " + updated);
                System.out.println("Après mise à jour:");
                service.afficher().forEach(System.out::println);
            }

            boolean deleted = service.supprimer(p);
            System.out.println("Supprimé: " + deleted);
            System.out.println("Liste après suppression:");
            service.afficher().forEach(System.out::println);

        } catch (SQLException e) {
            System.out.println("Erreur SQL: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
