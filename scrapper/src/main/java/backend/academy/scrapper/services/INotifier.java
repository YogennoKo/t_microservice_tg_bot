package backend.academy.scrapper.services;

public interface INotifier {
    void notify(Long id);

    void notifyBrokenLink(Long id);
}
