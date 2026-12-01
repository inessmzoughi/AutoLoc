package tn.esprit.autoloc.service;

public interface IGenericService<T, H>
        extends ILectureService<T, H>, IEcritureService<T, H>, ISuppressionService<H> {
}