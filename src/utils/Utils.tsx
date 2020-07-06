import {TablePaginationActionsProps} from "@material-ui/core/TablePagination/TablePaginationActions";
import {IconButton} from "@material-ui/core";
import React, {FC} from "react";
import {KeyboardArrowLeft, KeyboardArrowRight} from "@material-ui/icons";
import FirstPageIcon from '@material-ui/icons/FirstPage';
import LastPageIcon from '@material-ui/icons/LastPage';

const TablePaginationActions: FC<TablePaginationActionsProps> = (props: TablePaginationActionsProps) => {

    const {count, page, rowsPerPage, onChangePage} = props

    const first = (event: React.MouseEvent<HTMLButtonElement>) => {
        onChangePage(event, 0)
    }

    const back = (event: React.MouseEvent<HTMLButtonElement>) => {
        onChangePage(event, page - 1)
    }

    const next = (event: React.MouseEvent<HTMLButtonElement>) => {
        onChangePage(event, page + 1)
    }

    const last = (event: React.MouseEvent<HTMLButtonElement>) => {
        onChangePage(event, Math.max(0, Math.ceil(count / rowsPerPage) - 1))
    }

    return (
        <div style={{display: 'flex'}}>
            <IconButton onClick={first} disabled={page === 0} style={{outline: 'none'}}>
                <FirstPageIcon style={{color: 'white'}}/>
            </IconButton>
            <IconButton onClick={back} disabled={page === 0} style={{outline: 'none'}}>
                <KeyboardArrowLeft style={{color: 'white', outline: 'none', border: 'none'}}/>
            </IconButton>
            <IconButton onClick={next} disabled={page >= Math.ceil(count / rowsPerPage) - 1} style={{outline: 'none'}}>
                <KeyboardArrowRight style={{color: 'white', outline: 'none', border: 'none'}}/>
            </IconButton>
            <IconButton onClick={last} disabled={page >= Math.ceil(count / rowsPerPage) - 1} style={{outline: 'none'}}>
                <LastPageIcon style={{color: 'white', outline: 'none', border: 'none'}}/>
            </IconButton>
        </div>
    );
}
export default TablePaginationActions