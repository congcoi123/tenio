/*
The MIT License

Copyright (c) 2016-2026 kong <congcoi123@gmail.com>

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in
all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
THE SOFTWARE.
*/

package com.tenio.examples.example15;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
class ScoreService {

    static final int MAX_NAME_LENGTH = 32;
    private static final int MAX_POINTS = 1_000_000;

    private final ScoreRepository repository;

    ScoreService(ScoreRepository repository) {
        this.repository = repository;
    }

    static boolean isValidPlayerName(String name) {
        return name != null && !name.isBlank() && name.length() <= MAX_NAME_LENGTH;
    }

    @Transactional
    public Score submit(String playerName, Integer points) {
        if (!isValidPlayerName(playerName) || points == null || points < 0 || points > MAX_POINTS) {
            throw new IllegalArgumentException("Expected a name of 1–32 characters and 0–1,000,000 points");
        }
        return repository.save(new ScoreEntry(playerName, points)).summary();
    }

    @Transactional(readOnly = true)
    public List<Score> leaderboard() {
        return repository.findTop10ByOrderByPointsDescIdAsc().stream().map(ScoreEntry::summary).toList();
    }

    @Transactional(readOnly = true)
    public Optional<Score> find(long id) {
        return repository.findById(id).map(ScoreEntry::summary);
    }

    record Score(long id, String playerName, int points) {
    }
}
