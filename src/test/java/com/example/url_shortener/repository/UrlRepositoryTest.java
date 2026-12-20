package com.example.url_shortener.repository;

import com.example.url_shortener.entity.ShortUrl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
public class UrlRepositoryTest {

    @Autowired
    private ShortUrlRepository repository;

    @Test
    void shouldGenerateUniqueId() {

        //act
        Long firstId = repository.getNextId();
        Long secondId = repository.getNextId();

        assertThat(firstId).isNotNull();
        Assertions.assertNotNull(secondId);
        Assertions.assertNotEquals(firstId, secondId);
        assertThat(secondId).isGreaterThan(firstId);

    }

    @Test
    void shouldSaveShortUrl() {
        //Arrange
        Long id = repository.getNextId();

        ShortUrl shortUrl = ShortUrl
                .builder()
                .id(id)
                .shortCode("abc123")
                .originalUrl("https://google.com")
                .build();

        //Act
        ShortUrl saved = repository.saveAndFlush(shortUrl);

        //Assign
        assertThat(saved.getId()).isEqualTo(id);
        assertThat(saved.getShortCode()).isEqualTo("abc123");
        assertThat(saved.getOriginalUrl()).isEqualTo("https://google.com");
        assertThat(saved.isActive()).isEqualTo(true);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getVersion()).isZero();
    }

    @Test
    void shouldFindUrlIdByShortCode() {

        //Arrange
        String url = "https://google.com";
        ShortUrl shortUrl = ShortUrl
                .builder()
                .id(repository.getNextId())
                .shortCode("abc123")
                .originalUrl(url)
                .build();

        repository.saveAndFlush(shortUrl);

        //Act
        var result = repository.findByShortCode("abc123");

        //Assign
        assertThat(result).isPresent();
        assertThat(result.get().getOriginalUrl()).isEqualTo(url);

    }

    @Test
    void shouldReturnEmptyForUnknownShortCode() {

        //Act
        var result = repository.findByShortCode("unknown");

        //Assign
        assertThat(result).isEmpty();
    }

    @Test
    void shouldRejectDuplicateShortCode() {

        ShortUrl firstUrl = ShortUrl
                .builder()
                .id(repository.getNextId())
                .shortCode("duplicate")
                .originalUrl("https://google.com")
                .build();

        ShortUrl secondUrl = ShortUrl
                .builder()
                .id(repository.getNextId())
                .shortCode("duplicate")
                .originalUrl("https://github.com")
                .build();

        repository.saveAndFlush(firstUrl);

        assertThatThrownBy(() -> repository.saveAndFlush(secondUrl))
                .isInstanceOf(DataIntegrityViolationException.class);

    }
}
