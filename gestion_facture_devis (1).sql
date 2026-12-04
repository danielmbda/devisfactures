-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Hôte : 127.0.0.1
-- Généré le : ven. 04 déc. 2026 à 01:49
-- Version du serveur : 10.11.19-MariaDB
-- Version de PHP : 8.5.13

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de données : `gestion_facture_devis`
--

-- --------------------------------------------------------

--
-- Structure de la table `adresse`
--

CREATE TABLE `adresse` (
  `id_adresse` int(11) NOT NULL,
  `code_client` int(11) NOT NULL,
  `nature_adresse` varchar(50) DEFAULT NULL,
  `rue` varchar(150) DEFAULT NULL,
  `quartier` varchar(100) DEFAULT NULL,
  `ville` varchar(100) DEFAULT NULL,
  `boite_postale` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Structure de la table `article`
--

CREATE TABLE `article` (
  `ref_article` varchar(50) NOT NULL,
  `designation` varchar(150) NOT NULL,
  `nature_article` varchar(50) DEFAULT NULL,
  `prix_catalogue_ht` decimal(12,2) DEFAULT NULL,
  `code_unite` varchar(20) DEFAULT NULL,
  `code_famille` varchar(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Structure de la table `avoir`
--

CREATE TABLE `avoir` (
  `id_document` int(11) NOT NULL,
  `motif_avoir` text DEFAULT NULL,
  `id_facture_corrigee` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Structure de la table `client`
--

CREATE TABLE `client` (
  `code_client` int(11) NOT NULL,
  `type_client` varchar(50) DEFAULT NULL,
  `nom_client` varchar(150) NOT NULL,
  `niu_client` varchar(50) DEFAULT NULL,
  `telephone` varchar(50) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `archive` tinyint(1) DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Structure de la table `devis`
--

CREATE TABLE `devis` (
  `id_document` int(11) NOT NULL,
  `duree_validite_jours` int(11) DEFAULT 30
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Structure de la table `document`
--

CREATE TABLE `document` (
  `id_document` int(11) NOT NULL,
  `numero` varchar(50) NOT NULL,
  `type_document` enum('DEVIS','FACTURE','AVOIR') NOT NULL,
  `date_creation` date DEFAULT NULL,
  `date_emission` date DEFAULT NULL,
  `statut` varchar(50) DEFAULT 'brouillon',
  `taux_remise` decimal(5,2) DEFAULT 0.00,
  `montant_remise` decimal(12,2) DEFAULT 0.00,
  `exonere` tinyint(1) DEFAULT 0,
  `motif_exoneration` text DEFAULT NULL,
  `code_client` int(11) NOT NULL,
  `id_utilisateur` int(11) DEFAULT NULL,
  `code_taux` varchar(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Structure de la table `entreprise`
--

CREATE TABLE `entreprise` (
  `id_entreprise` int(11) NOT NULL,
  `raison_sociale` varchar(150) NOT NULL,
  `sigle` varchar(50) DEFAULT NULL,
  `niu` varchar(50) DEFAULT NULL,
  `rccm` varchar(50) DEFAULT NULL,
  `coordonnees` text DEFAULT NULL,
  `banque_et_rib` text DEFAULT NULL,
  `conditions_paiement` text DEFAULT NULL,
  `logo` varchar(255) DEFAULT NULL,
  `cachet` varchar(255) DEFAULT NULL,
  `signature` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Structure de la table `facture`
--

CREATE TABLE `facture` (
  `id_document` int(11) NOT NULL,
  `date_echeance` date DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Structure de la table `famille`
--

CREATE TABLE `famille` (
  `code_famille` varchar(20) NOT NULL,
  `libelle_famille` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `famille`
--

INSERT INTO `famille` (`code_famille`, `libelle_famille`) VALUES
('PREST', 'Prestation'),
('PROD', 'Produit');

-- --------------------------------------------------------

--
-- Structure de la table `journal`
--

CREATE TABLE `journal` (
  `id_journal` int(11) NOT NULL,
  `horodatage` datetime DEFAULT current_timestamp(),
  `action` varchar(100) DEFAULT NULL,
  `table_cible` varchar(50) DEFAULT NULL,
  `id_cible` varchar(50) DEFAULT NULL,
  `detail` text DEFAULT NULL,
  `id_utilisateur` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Structure de la table `ligne`
--

CREATE TABLE `ligne` (
  `num_ligne` int(11) NOT NULL,
  `num_section` int(11) NOT NULL,
  `ref_article` varchar(50) DEFAULT NULL,
  `libelle_ligne` varchar(200) DEFAULT NULL,
  `quantite` decimal(10,2) DEFAULT 1.00,
  `nb_jours` decimal(10,2) DEFAULT 1.00,
  `nb_personnes` int(11) DEFAULT 1,
  `pu_applique_ht` decimal(12,2) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Structure de la table `reglement`
--

CREATE TABLE `reglement` (
  `num_reglement` int(11) NOT NULL,
  `id_document` int(11) NOT NULL,
  `date_reglement` date DEFAULT NULL,
  `montant` decimal(12,2) NOT NULL,
  `mode_paiement` varchar(50) DEFAULT NULL,
  `reference_paiement` varchar(100) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Structure de la table `section`
--

CREATE TABLE `section` (
  `num_section` int(11) NOT NULL,
  `id_document` int(11) NOT NULL,
  `titre_section` varchar(150) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Structure de la table `taux_tva`
--

CREATE TABLE `taux_tva` (
  `code_taux` varchar(20) NOT NULL,
  `libelle_taux` varchar(100) DEFAULT NULL,
  `taux` decimal(5,2) NOT NULL,
  `date_effet` date DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `taux_tva`
--

INSERT INTO `taux_tva` (`code_taux`, `libelle_taux`, `taux`, `date_effet`) VALUES
('TVA0', 'Exonéré', 0.00, '2024-01-01'),
('TVA19.25', 'TVA 19.25%', 19.25, '2024-01-01');

-- --------------------------------------------------------

--
-- Structure de la table `unite`
--

CREATE TABLE `unite` (
  `code_unite` varchar(20) NOT NULL,
  `libelle_unite` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `unite`
--

INSERT INTO `unite` (`code_unite`, `libelle_unite`) VALUES
('JOUR', 'Jour'),
('PERS', 'Personne'),
('U', 'Unité');

-- --------------------------------------------------------

--
-- Structure de la table `utilisateur`
--

CREATE TABLE `utilisateur` (
  `id_utilisateur` int(11) NOT NULL,
  `login` varchar(50) NOT NULL,
  `nom_utilisateur` varchar(100) NOT NULL,
  `hash_mot_de_passe` varchar(255) NOT NULL,
  `role` varchar(50) DEFAULT 'utilisateur',
  `actif` tinyint(1) DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `utilisateur`
--

INSERT INTO `utilisateur` (`id_utilisateur`, `login`, `nom_utilisateur`, `hash_mot_de_passe`, `role`, `actif`) VALUES
(1, 'admin', 'Administrateur', 'admin123', 'admin', 1);

--
-- Index pour les tables déchargées
--

--
-- Index pour la table `adresse`
--
ALTER TABLE `adresse`
  ADD PRIMARY KEY (`id_adresse`),
  ADD KEY `code_client` (`code_client`);

--
-- Index pour la table `article`
--
ALTER TABLE `article`
  ADD PRIMARY KEY (`ref_article`),
  ADD KEY `code_unite` (`code_unite`),
  ADD KEY `code_famille` (`code_famille`);

--
-- Index pour la table `avoir`
--
ALTER TABLE `avoir`
  ADD PRIMARY KEY (`id_document`),
  ADD KEY `id_facture_corrigee` (`id_facture_corrigee`);

--
-- Index pour la table `client`
--
ALTER TABLE `client`
  ADD PRIMARY KEY (`code_client`);

--
-- Index pour la table `devis`
--
ALTER TABLE `devis`
  ADD PRIMARY KEY (`id_document`);

--
-- Index pour la table `document`
--
ALTER TABLE `document`
  ADD PRIMARY KEY (`id_document`),
  ADD UNIQUE KEY `numero` (`numero`),
  ADD KEY `code_client` (`code_client`),
  ADD KEY `id_utilisateur` (`id_utilisateur`),
  ADD KEY `code_taux` (`code_taux`);

--
-- Index pour la table `entreprise`
--
ALTER TABLE `entreprise`
  ADD PRIMARY KEY (`id_entreprise`);

--
-- Index pour la table `facture`
--
ALTER TABLE `facture`
  ADD PRIMARY KEY (`id_document`);

--
-- Index pour la table `famille`
--
ALTER TABLE `famille`
  ADD PRIMARY KEY (`code_famille`);

--
-- Index pour la table `journal`
--
ALTER TABLE `journal`
  ADD PRIMARY KEY (`id_journal`),
  ADD KEY `id_utilisateur` (`id_utilisateur`);

--
-- Index pour la table `ligne`
--
ALTER TABLE `ligne`
  ADD PRIMARY KEY (`num_ligne`),
  ADD KEY `num_section` (`num_section`),
  ADD KEY `ref_article` (`ref_article`);

--
-- Index pour la table `reglement`
--
ALTER TABLE `reglement`
  ADD PRIMARY KEY (`num_reglement`),
  ADD KEY `id_document` (`id_document`);

--
-- Index pour la table `section`
--
ALTER TABLE `section`
  ADD PRIMARY KEY (`num_section`),
  ADD KEY `id_document` (`id_document`);

--
-- Index pour la table `taux_tva`
--
ALTER TABLE `taux_tva`
  ADD PRIMARY KEY (`code_taux`);

--
-- Index pour la table `unite`
--
ALTER TABLE `unite`
  ADD PRIMARY KEY (`code_unite`);

--
-- Index pour la table `utilisateur`
--
ALTER TABLE `utilisateur`
  ADD PRIMARY KEY (`id_utilisateur`),
  ADD UNIQUE KEY `login` (`login`);

--
-- AUTO_INCREMENT pour les tables déchargées
--

--
-- AUTO_INCREMENT pour la table `adresse`
--
ALTER TABLE `adresse`
  MODIFY `id_adresse` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT pour la table `client`
--
ALTER TABLE `client`
  MODIFY `code_client` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT pour la table `document`
--
ALTER TABLE `document`
  MODIFY `id_document` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT pour la table `entreprise`
--
ALTER TABLE `entreprise`
  MODIFY `id_entreprise` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT pour la table `journal`
--
ALTER TABLE `journal`
  MODIFY `id_journal` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT pour la table `ligne`
--
ALTER TABLE `ligne`
  MODIFY `num_ligne` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT pour la table `reglement`
--
ALTER TABLE `reglement`
  MODIFY `num_reglement` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT pour la table `section`
--
ALTER TABLE `section`
  MODIFY `num_section` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT pour la table `utilisateur`
--
ALTER TABLE `utilisateur`
  MODIFY `id_utilisateur` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- Contraintes pour les tables déchargées
--

--
-- Contraintes pour la table `adresse`
--
ALTER TABLE `adresse`
  ADD CONSTRAINT `adresse_ibfk_1` FOREIGN KEY (`code_client`) REFERENCES `client` (`code_client`) ON DELETE CASCADE;

--
-- Contraintes pour la table `article`
--
ALTER TABLE `article`
  ADD CONSTRAINT `article_ibfk_1` FOREIGN KEY (`code_unite`) REFERENCES `unite` (`code_unite`),
  ADD CONSTRAINT `article_ibfk_2` FOREIGN KEY (`code_famille`) REFERENCES `famille` (`code_famille`);

--
-- Contraintes pour la table `avoir`
--
ALTER TABLE `avoir`
  ADD CONSTRAINT `avoir_ibfk_1` FOREIGN KEY (`id_document`) REFERENCES `document` (`id_document`) ON DELETE CASCADE,
  ADD CONSTRAINT `avoir_ibfk_2` FOREIGN KEY (`id_facture_corrigee`) REFERENCES `facture` (`id_document`);

--
-- Contraintes pour la table `devis`
--
ALTER TABLE `devis`
  ADD CONSTRAINT `devis_ibfk_1` FOREIGN KEY (`id_document`) REFERENCES `document` (`id_document`) ON DELETE CASCADE;

--
-- Contraintes pour la table `document`
--
ALTER TABLE `document`
  ADD CONSTRAINT `document_ibfk_1` FOREIGN KEY (`code_client`) REFERENCES `client` (`code_client`),
  ADD CONSTRAINT `document_ibfk_2` FOREIGN KEY (`id_utilisateur`) REFERENCES `utilisateur` (`id_utilisateur`),
  ADD CONSTRAINT `document_ibfk_3` FOREIGN KEY (`code_taux`) REFERENCES `taux_tva` (`code_taux`);

--
-- Contraintes pour la table `facture`
--
ALTER TABLE `facture`
  ADD CONSTRAINT `facture_ibfk_1` FOREIGN KEY (`id_document`) REFERENCES `document` (`id_document`) ON DELETE CASCADE;

--
-- Contraintes pour la table `journal`
--
ALTER TABLE `journal`
  ADD CONSTRAINT `journal_ibfk_1` FOREIGN KEY (`id_utilisateur`) REFERENCES `utilisateur` (`id_utilisateur`);

--
-- Contraintes pour la table `ligne`
--
ALTER TABLE `ligne`
  ADD CONSTRAINT `ligne_ibfk_1` FOREIGN KEY (`num_section`) REFERENCES `section` (`num_section`) ON DELETE CASCADE,
  ADD CONSTRAINT `ligne_ibfk_2` FOREIGN KEY (`ref_article`) REFERENCES `article` (`ref_article`);

--
-- Contraintes pour la table `reglement`
--
ALTER TABLE `reglement`
  ADD CONSTRAINT `reglement_ibfk_1` FOREIGN KEY (`id_document`) REFERENCES `facture` (`id_document`) ON DELETE CASCADE;

--
-- Contraintes pour la table `section`
--
ALTER TABLE `section`
  ADD CONSTRAINT `section_ibfk_1` FOREIGN KEY (`id_document`) REFERENCES `document` (`id_document`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
