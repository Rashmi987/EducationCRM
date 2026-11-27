package in.sp.main.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import in.sp.main.entities.Orders;

public interface OrdersRepository extends JpaRepository<Orders, Long>{
	String SELECT_QUERY = "select o.date_of_purchase, c.description, c.image_url, c.name, c.updated_on from orders o JOIN course c ON o.course_name=c.name where o.user_email=:email";
	
	@Query(value = SELECT_QUERY, nativeQuery = true)
	List<Object[]> findPurchasedCourseByEmail(@Param("email") String email);
}
