INSERT INTO publication_types (name) VALUES
                                         ('Buch'),
                                         ('Magazin'),
                                         ('Artikel'),
                                         ('Thesis');

INSERT INTO tags (name) VALUES
                            ('Thriller'),
                            ('Bestseller'),
                            ('Roman'),
                            ('Neuerscheinung'),
                            ('Mystery'),
                            ('International');

INSERT INTO borrowers (first_name, last_name, matriculation_number) VALUES
                                                                        ('Anna', 'Albers', '123456'),
                                                                        ('Ben', 'Becker', '234567'),
                                                                        ('Clara', 'Christensen', '345678');

INSERT INTO publications (
    pub_key,
    title,
    authors,
    publication_date,
    publisher,
    type_id,
    isbn,
    stock_count
) VALUES
      (
          'PUB-001',
          'Der Nachbar',
          'Sebastian Fitzek',
          '2019-05-23',
          'Droemer Knaur',
          (SELECT id FROM publication_types WHERE name = 'Buch'),
          '9783426281758',
          4
      ),
      (
          'PUB-002',
          'Die Holländerinnen',
          'Dorothee Elmiger',
          '2023-08-16',
          'Hanser',
          (SELECT id FROM publication_types WHERE name = 'Buch'),
          '9783446282988',
          2
      ),
      (
          'PUB-003',
          'The Secret of Secrets',
          'Dan Brown',
          '2017-02-11',
          'Corgi',
          (SELECT id FROM publication_types WHERE name = 'Buch'),
          '9783785727706',
          3
      );

INSERT INTO publication_tags (publication_id, tag_id) VALUES
                                                          (
                                                              (SELECT id FROM publications WHERE pub_key = 'PUB-001'),
                                                              (SELECT id FROM tags WHERE name = 'Thriller')
                                                          ),
                                                          (
                                                              (SELECT id FROM publications WHERE pub_key = 'PUB-001'),
                                                              (SELECT id FROM tags WHERE name = 'Bestseller')
                                                          ),
                                                          (
                                                              (SELECT id FROM publications WHERE pub_key = 'PUB-002'),
                                                              (SELECT id FROM tags WHERE name = 'Roman')
                                                          ),
                                                          (
                                                              (SELECT id FROM publications WHERE pub_key = 'PUB-002'),
                                                              (SELECT id FROM tags WHERE name = 'Neuerscheinung')
                                                          ),
                                                          (
                                                              (SELECT id FROM publications WHERE pub_key = 'PUB-003'),
                                                              (SELECT id FROM tags WHERE name = 'Mystery')
                                                          ),
                                                          (
                                                              (SELECT id FROM publications WHERE pub_key = 'PUB-003'),
                                                              (SELECT id FROM tags WHERE name = 'International')
                                                          );

-- Viktorias Testdaten fürs Mahnwesen
INSERT INTO borrowings (id, publication_id, borrower_id, issue_date, due_date, return_date, lost, lost_date)
VALUES (1, 1, 1, '2025-09-01', '2025-09-21', NULL, FALSE, NULL);

INSERT INTO borrowings (id, publication_id, borrower_id, issue_date, due_date, return_date, lost, lost_date)
VALUES (3, 3, 3, '2025-10-01', '2025-10-21', NULL, FALSE, NULL);

INSERT INTO borrowings (id, publication_id, borrower_id, issue_date, due_date, return_date, lost, lost_date)
VALUES (2, 2, 2, '2025-08-01', '2025-08-21', NULL, FALSE, NULL);

INSERT INTO reminders (id, borrowing_id, level, reminder_date)
VALUES ('11111111-1111-1111-1111-111111111111', 1, 1, '2025-09-25');

INSERT INTO reminders (id, borrowing_id, level, reminder_date)
VALUES ('22222222-2222-2222-2222-222222222222', 1, 2, '2025-10-01');

INSERT INTO reminders (id, borrowing_id, level, reminder_date)
VALUES ('33333333-3333-3333-3333-333333333333', 3, 4, '2025-09-25');
