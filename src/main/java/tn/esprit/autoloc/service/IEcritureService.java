package tn.esprit.autoloc.service;

public interface IEcritureService<T, H> {
    boolean check(T entity, boolean isNew);
    T create(T entity);
    T update(H id, T entity);
}