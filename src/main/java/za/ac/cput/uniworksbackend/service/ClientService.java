package za.ac.cput.uniworksbackend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import za.ac.cput.uniworksbackend.domain.Client;
import za.ac.cput.uniworksbackend.repository.ClientRepository;

import java.util.List;

@Service
public class ClientService implements IClientService {

    private final ClientRepository repository;

    @Autowired
    public ClientService(ClientRepository repository) {
        this.repository = repository;
    }

    @Override
    public Client create(Client client) {
        return this.repository.save(client);
    }

    @Override
    public Client read(Long clientId) {
        return this.repository.findById(clientId).orElse(null);
    }

    @Override
    public Client update(Client client) {
        if (this.repository.existsById(client.getClientId())) {
            return this.repository.save(client);
        }
        return null;
    }

    @Override
    public boolean delete(Long clientId) {
        if (this.repository.existsById(clientId)) {
            this.repository.deleteById(clientId);
            return true;
        }
        return false;
    }

    @Override
    public List<Client> getAll() {
        return this.repository.findAll();
    }
}