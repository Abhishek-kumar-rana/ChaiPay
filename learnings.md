

# Learnings
 
## Saturday:
    
1. Liquibase for schema migration.
2. 



### These are the problem i faced while in setup.
1. Maven configuration in IntelliJ IDEA.
2. Docker Compose file path issues.
3. PostgreSQL Docker connectivity.
4. pgAdmin server registration and database visibility.
5. PostgreSQL timezone configuration.
6. Liquibase changelog path configuration.
7. Literal TAB characters in YAML indentation.
8. YAML indentation and syntax errors.


Annotation	Responsibility

@Entity -	Registers this class as a JPA entity.

@Table	- Maps it to the merchant table.

@Id	Defines the primary key.

@GeneratedValue	Generates UUID automatically.

@Column	Maps Java fields to database columns.

@Enumerated	Stores enum names such as ACTIVE.

@Getter	Generates getter methods through Lombok.

@NoArgsConstructor	Provides the constructor required by JPA.

@PrePersist	Sets the creation timestamp before insertion.

Annotation	Purpose
@RestController	Exposes REST API endpoints
@RequestMapping	Sets the common URL prefix
@PostMapping	Handles HTTP POST requests
@RequestBody	Converts JSON into Java DTO
@Valid	Triggers DTO validation
ResponseEntity	Controls HTTP status and response body


# DAY 2
 ### // from SQL performance.
 eg. Fetch latest 20 payments for a merchant

EXPLAIN
\
Shows PostgreSQL's execution strategy

ANALYZE
\
Executes the query and measures actual performance

BUFFERS
\
Shows database page/cache activity

Performance diagnosis
\
Identify bottlenecks and decide which indexes are needed.





