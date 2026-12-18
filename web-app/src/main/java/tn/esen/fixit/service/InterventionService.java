
package tn.esen.fixit.service;

import java.util.List;

import tn.esen.fixit.dao.InterventionDao;
import tn.esen.fixit.model.Intervention;

public class InterventionService {

    private final InterventionDao interventionDao;

    public InterventionService() {
        this.interventionDao = new InterventionDao();
    }

    public List<Intervention> getByTicket(Long ticketId) {
        if (ticketId == null || ticketId <= 0) {
            throw new ValidationException(
                    "ticketId",
                    "Identifiant du ticket invalide."
            );
        }

        return interventionDao.findByTicket(ticketId);
    }
}
