package fr.esgi.rpgapi.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class RandomServiceTest {

    @Test
    @DisplayName("newRandom returns value in [1..max] and uses underlying Random.nextInt(max)")
    void newRandom_basic() {
        Random mockRandom = mock(Random.class);
        when(mockRandom.nextInt(10)).thenReturn(4); // 0-based -> expect 5

        RandomService service = new RandomService(mockRandom);
        int val = service.newRandom(10);
        assertThat(val).isEqualTo(5);
        verify(mockRandom, times(1)).nextInt(10);
    }

    @Test
    @DisplayName("newRandom with max=1 always returns 1")
    void newRandom_maxOne_returnsOne() {
        Random mockRandom = mock(Random.class);
        when(mockRandom.nextInt(1)).thenReturn(0);
        RandomService service = new RandomService(mockRandom);
        assertThat(service.newRandom(1)).isEqualTo(1);
        verify(mockRandom).nextInt(1);
    }
}
