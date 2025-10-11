-- Add default_mode column to profiles table
ALTER TABLE profiles 
ADD COLUMN default_mode VARCHAR(20) DEFAULT 'general';

-- Update existing profiles to have general mode
UPDATE profiles 
SET default_mode = 'general' 
WHERE default_mode IS NULL;