USE lms_db;

-- Insert the 4 default user roles
INSERT IGNORE INTO roles (name) VALUES
  ('ROLE_ADMIN'),
  ('ROLE_INSTRUCTOR'),
  ('ROLE_LEARNER'),
  ('ROLE_EVALUATOR');
