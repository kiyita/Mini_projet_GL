USE `2526_INFO2_ROUCHOUZE_BIHET`;

DELIMITER $$

CREATE PROCEDURE supprimer_circuits_passes()
BEGIN
    DELETE FROM circuit
    WHERE date_depart < CURDATE();
END$$


CREATE PROCEDURE supprimer_reservations_impayees_client(
    IN p_id_client VARCHAR(45)
)
BEGIN
    -- Suppression des réservations impayées pour un client
    DELETE r
    FROM reservation r
    JOIN circuit c ON r.circuit = c.id_circuit
    WHERE r.statut = 0
      AND r.client = p_id_client
      AND c.date_depart < DATE_ADD(CURDATE(), INTERVAL 1 MONTH);
END$$

DELIMITER ;
