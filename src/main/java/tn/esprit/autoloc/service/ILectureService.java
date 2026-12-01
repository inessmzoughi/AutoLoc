package tn.esprit.autoloc.service;

import java.util.List;

public interface ILectureService<T, J> {
    T findById(J id);
    List<T> findAll();
}