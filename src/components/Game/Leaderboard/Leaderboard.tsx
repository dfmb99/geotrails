import React, {FC, useEffect, useState} from 'react';
import './Leaderboard.css'
import {connect} from "react-redux";
import {feedbackToProps, StateProps, stateToProps} from "../../../store/appStore";
import {RouteComponentProps} from "react-router";
import {AllUsersOrder, User} from "../../../http/httpTypes";
import {
    Avatar,
    Paper,
    Table,
    TableBody,
    TableCell,
    TableFooter,
    TableHead, TablePagination,
    TableRow
} from "@material-ui/core";
import TablePaginationActions from "../../../utils/Utils";
import {getUsersDir} from "../../../http/http";
import {FaCrown, GiPodium, IoIosPodium, IoMdPodium, IoMdTrophy} from "react-icons/all";
import Moment from "react-moment";
import Badge from "@material-ui/core/Badge";

interface IProps extends StateProps, RouteComponentProps<any> {
}

const Leaderboard: FC<IProps> = (props) => {

    const [users, setUsers] = useState<User[]>([])
    const [page, setPage] = useState<number>(0)
    const [elements, setElements] = useState<number>(10)
    const [value, setValue] = useState<AllUsersOrder>( {by: '', value: '', order: 'score'})
    const [total, setTotal] = useState<number>(0)



    useEffect(() => {
        if(props.token !== '')
            getUsersDir(props.token, page, elements, value, 'DESC', props.idiom.idiom).then(
                response=>{
                    setUsers(response.data.content)
                    setTotal(response.data.total)
                    console.log(response.data.content)
                }
            )
    }, [props.token, page, elements, value])

    const changePage = (event: React.MouseEvent<HTMLButtonElement> | null, page: number) => {
        setPage(page)
    }

    const changePageSize = (event: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
        setElements(parseInt(event.target.value, 10))
    }

  return (
    <div>
        <h2  className='leaderboard-title-wrapper'>Leaderboard</h2>

        {users.length !==0 ?
        <div className='podium'>
            <div className='podium-place-wrapper'>
                <p className='podium-names'>1º</p>
                <p className='podium-names'>2º</p>
                <p className='podium-names'>3º</p>
            </div>

            <div className='podium-avatar-wrapper'>
                <div>
                    <Badge style={{ transform:"scale(4)"}}
                        overlap="circle"
                        anchorOrigin={{
                            vertical: 'top',
                            horizontal: 'right',
                        }}
                        badgeContent={<FaCrown className='first-place-icon'/>}
                    >
                        <Avatar  src={users[0].photo} />
                    </Badge>
                    <p className='podium-names'>{users[0].username}</p>
                </div>
                <div>
                    <Avatar className='avatar' src={users[1].photo}/>
                    <p className='podium-names'>{users[1].username}</p>
                </div>
                <div>
                    <Avatar className='avatar' src={users[2].photo}/>
                    <p className='podium-names'>{users[2].username}</p>
                </div>
            </div>


        </div>

        :null}


        <h4  className='leaderboard-table-title-wrapper'>{props.idiom.leaderboard.scoresTitle}</h4>
        <Paper className='wrapper-all-users'>
            <Table stickyHeader>
                <TableHead>
                    <TableRow className='table-users-head-cells-wrapper'>
                        <TableCell style={{minWidth: '5%'}}>{props.idiom.leaderboard.place}</TableCell>
                        <TableCell>{props.idiom.leaderboard.user}</TableCell>
                        <TableCell>{props.idiom.leaderboard.scores}</TableCell>

                    </TableRow>
                </TableHead>
                <TableBody>
                    {users.map((u:User, i:number) =>(
                        <TableRow className='general-users-table-cell-wrapper'>
                            <TableCell>{i +1}º</TableCell>
                            <TableCell>
                                <TableCell style={{borderBottom:"none"}}><Avatar  className='profile-icon' src={u.photo}/></TableCell>
                                <TableCell style={{borderBottom:"none", fontSize:"15px"}}>{u.username}</TableCell>
                            </TableCell>

                            <TableCell><b>{u.score}</b></TableCell>

                        </TableRow>
                    ))}
                </TableBody>
                <TableFooter>
                    <TableRow className='table-users-head-cells-wrapper'>
                        <TablePagination onChangePage={changePage} count={total} rowsPerPage={elements} page={page}
                                         rowsPerPageOptions={[10, 20, 25]} onChangeRowsPerPage={changePageSize}
                                         labelRowsPerPage={props.idiom.allUsers.usersPerPage} colSpan={10}
                                         ActionsComponent={TablePaginationActions}/>

                    </TableRow>

                </TableFooter>
            </Table>
        </Paper>

    </div>
  );
}

export default connect(stateToProps, feedbackToProps)(Leaderboard);
