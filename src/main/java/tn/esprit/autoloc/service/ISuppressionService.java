package tn.esprit.autoloc.service;

public interface ISuppressionService<Q> {
    void deleteById(Q id);
}