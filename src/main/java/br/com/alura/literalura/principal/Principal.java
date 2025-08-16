package br.com.alura.literalura.principal;

import br.com.alura.literalura.dto.AutorDTO;
import br.com.alura.literalura.dto.LivroDTO;
import br.com.alura.literalura.dto.ResponseLivrosDTO;
import br.com.alura.literalura.model.Autor;
import br.com.alura.literalura.model.Livro;
import br.com.alura.literalura.service.AutorService;
import br.com.alura.literalura.service.ConsumoAPI;
import br.com.alura.literalura.service.ConverteDados;
import br.com.alura.literalura.service.LivroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

@Component
public class Principal {

    @Autowired
    private LivroService livroService;

    @Autowired
    private AutorService autorService;

    @Autowired
    private ConsumoAPI consumoAPI;

    @Autowired
    private ConverteDados converteDados;

    private static final String BASE_URL = "https://gutendex.com/books/";

    public void mostrarMenu() {
        Scanner scanner = new Scanner(System.in);
        int opcao;

        do {
            System.out.println("Escolha o número de sua opção: ");
            System.out.println("1 - Buscar livro pelo título");
            System.out.println("2 - Listar livros registrados");
            System.out.println("3 - Listar autores registrados");
            System.out.println("4 - Listar autores vivos em um determinado ano");
            System.out.println("5 - Listar livros em um determinado idioma");
            System.out.println("0 - Sair");
            opcao = scanner.nextInt();
            scanner.nextLine();

            switch (opcao) {

                case 1:

                    System.out.println("Digite o título do livro: ");
                    String titulo = scanner.nextLine();

                    try {

                        String encodedTitulo = URLEncoder.encode(titulo, StandardCharsets.UTF_8);
                        String json = consumoAPI.obterDados(BASE_URL + "?search=" + encodedTitulo);
                        ResponseLivrosDTO respostaLivrosDTO = converteDados.obterDados(json, ResponseLivrosDTO.class);
                        List<LivroDTO> livrosDTO = respostaLivrosDTO.getLivros();

                        if (livrosDTO.isEmpty()) {

                            System.out.println("Livro não encontrado na API");

                        } else {

                            boolean livroRegistrado = false;

                            for (LivroDTO livroDTO : livrosDTO) {

                                if (livroDTO.getTitulo().equalsIgnoreCase(titulo)) {

                                    Optional<Livro> livroExistente = livroService.buscarLivroPorTitulo(titulo);

                                    if (livroExistente.isPresent()) {

                                        System.out.println("Detalhe: O livro (título) = " + titulo + " já está registrado! ");
                                        System.out.println("Não se pode registrar o mesmo livro mais de uma vez");
                                        livroRegistrado = true;
                                        break;

                                    } else {

                                        Livro livro = new Livro();
                                        livro.setTitulo(livroDTO.getTitulo());
                                        livro.setIdioma(livroDTO.getIdiomas().get(0));
                                        livro.setNumeroDownloads(livroDTO.getTotalDownloads());

                                        // Buscar ou criar o autor
                                        AutorDTO primeiroAutorDTO = livroDTO.getAutores().get(0);
                                        Autor autor = autorService.buscarAutorPorNome(primeiroAutorDTO.getNome())
                                                .orElseGet(() -> {
                                                    Autor novoAutor = new Autor();
                                                    novoAutor.setNome(primeiroAutorDTO.getNome());
                                                    novoAutor.setAnoNascimento(primeiroAutorDTO.getAnoNascimento());
                                                    novoAutor.setAnoFalecimento(primeiroAutorDTO.getAnoFalecimento());
                                                    return autorService.criarAutor(novoAutor);
                                                });

                                        livro.setAutor(autor);

                                        livroService.registrarLivro(livro);

                                        System.out.println("Livro registrado com sucesso: " + livro.getTitulo());
                                        mostrarDetalhesLivro(livroDTO);
                                        livroRegistrado = true;
                                        break;
                                    }
                                }
                            }
                            if (!livroRegistrado) {
                                System.out.println("Não encontramos um livro com o título " + titulo + "Dentro da API");
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("Erro ao obter dados da API: " + e.getMessage());
                    }
                    break;

                case 2:
                    livroService.listarLivros().forEach(livro -> {
                        System.out.println("------LIVRO------");
                        System.out.println("Título: " + livro.getTitulo());
                        System.out.println("Autor: " + (livro.getAutor() != null ? livro.getAutor(): "Desconhecido"));
                        System.out.println("Idioma: " + livro.getIdioma());
                        System.out.println("Total de Downloads: " + livro.getNumeroDownloads());
                    });
                    break;

                case 3:
                    autorService.listarAutores().forEach(autor -> {
                        System.out.println("------AUTOR------");
                        System.out.println("Autor: " + autor.getNome());
                        System.out.println("Data de nascimento: " + autor.getAnoNascimento());
                        System.out.println("Data de falecimento: " + autor.getAnoFalecimento());
                        String livros = autor.getLivros().stream()
                                .map(Livro::getTitulo)
                                .collect(Collectors.joining(", "));
                        System.out.println("Livros: [ " + livros + " ]");
                    });
                    break;

                case 4:
                    System.out.print("Digite o ano em que deseja buscar autor(es) vivos: ");
                    int ano = scanner.nextInt();
                    scanner.nextLine();
                    List<Autor> autoresVivos = autorService.listarAutoresVivosEmAno(ano);
                    if (autoresVivos.isEmpty()) {
                        System.out.println("Não foram encontrados autores vivos no ano " + ano);
                    } else {
                        autoresVivos.forEach((Autor autor) -> {
                            System.out.println("-------AUTOR-------");
                            System.out.println("Autor: " + autor.getNome());
                            System.out.println("Ano de nascimento: " + autor.getAnoNascimento());
                            System.out.println("Ano de falecimento: " + autor.getAnoFalecimento());
                            System.out.println("Livros: " + autor.getLivros().size());
                        });
                    }
                    break;

                case 5:
                    System.out.println("Digite o idioma:");
                    System.out.println("es");
                    System.out.println("en");
                    System.out.println("fr");
                    System.out.println("pt");
                    String idioma = scanner.nextLine();

                    if ("es".equalsIgnoreCase(idioma) || "en".equalsIgnoreCase(idioma) || "fr".equalsIgnoreCase(idioma) || "pt".equalsIgnoreCase(idioma)) {

                        livroService.listarLivrosPorIdioma(idioma).forEach((Livro livro) -> {
                            System.out.println("-------LIVRO-------");
                            System.out.println("Título: " + livro.getTitulo());
                            System.out.println("Autor: " + (livro.getAutor() != null ? livro.getAutor() : "Desconhecido"));
                            System.out.println("Idioma: " + livro.getIdioma());
                            System.out.println("Número de downloads: " + livro.getNumeroDownloads());
                        });

                    } else {
                        System.out.println("Idioma inválido, tente novamente! ");
                    }
                    break;

                    case 0:
                    System.out.println("Saindo...");
                    break;
                default:
                    System.out.println("Opção inválida, tente novamente! ");
            }
        } while (opcao != 0);

        scanner.close();
    }

    private void mostrarDetalhesLivro(LivroDTO livroDTO) {
        System.out.println("-------LIVRO-------");
        System.out.println("Título: " + livroDTO.getTitulo());
        System.out.println("Autor: " + (livroDTO.getAutores().isEmpty() ? "Desconhecido" : livroDTO.getAutores().get(0)));
        System.out.println("Idioma: " + livroDTO.getIdiomas().get(0));
        System.out.println("Número de downloads: " + livroDTO.getTotalDownloads());
    }

}
