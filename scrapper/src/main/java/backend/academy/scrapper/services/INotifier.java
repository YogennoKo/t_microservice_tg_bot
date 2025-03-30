package backend.academy.scrapper.services;

public interface INotifier {
    void notify(Long id, Object data);

    void notifyBrokenLink(Long id);
}
